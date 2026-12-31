package com.wonder.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class AuthService {

    private static final Duration SESSION_TTL = Duration.ofHours(24);

    public static class AuthUser {
        private final Long id;
        private final String username;
        private final String passwordHash;
        private final String role;
        private final int tokenVersion;
        private final boolean enabled;

        public AuthUser(
                Long id,
                String username,
                String passwordHash,
                String role,
                int tokenVersion,
                boolean enabled
        ) {
            this.id = id;
            this.username = username;
            this.passwordHash = passwordHash;
            this.role = role;
            this.tokenVersion = tokenVersion;
            this.enabled = enabled;
        }

        public Long getId() { return id; }
        public String getUsername() { return username; }
        public String getPasswordHash() { return passwordHash; }
        public String getRole() { return role; }
        public int getTokenVersion() { return tokenVersion; }
        public boolean isEnabled() { return enabled; }
    }

    public interface UserAuthStore {
        AuthUser findByUsername(String username);
        AuthUser findById(Long userId);
    }

    public static class TokenPair {
        private final String accessToken;
        private final Instant accessExpiresAt;
        private final String refreshToken;
        private final Instant refreshExpiresAt;
        private final String role;

        public TokenPair(
                String accessToken,
                Instant accessExpiresAt,
                String refreshToken,
                Instant refreshExpiresAt,
                String role
        ) {
            this.accessToken = accessToken;
            this.accessExpiresAt = accessExpiresAt;
            this.refreshToken = refreshToken;
            this.refreshExpiresAt = refreshExpiresAt;
            this.role = role;
        }

        public String getAccessToken() { return accessToken; }
        public Instant getAccessExpiresAt() { return accessExpiresAt; }
        public String getRefreshToken() { return refreshToken; }
        public Instant getRefreshExpiresAt() { return refreshExpiresAt; }
        public String getRole() { return role; }
    }

    private final UserAuthStore userStore;
    private final JdbcAdminAuthStore adminAuthStore;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RedisAuthService redisAuthService;
    private final RefreshTokenService refreshTokenService;
    private final RefreshTokenService.RefreshTokenStore refreshTokenStore;

    public AuthService(
            UserAuthStore userStore,
            JdbcAdminAuthStore adminAuthStore,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RedisAuthService redisAuthService,
            RefreshTokenService refreshTokenService,
            RefreshTokenService.RefreshTokenStore refreshTokenStore
    ) {
        this.userStore = userStore;
        this.adminAuthStore = adminAuthStore;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.redisAuthService = redisAuthService;
        this.refreshTokenService = refreshTokenService;
        this.refreshTokenStore = refreshTokenStore;
    }

    public TokenPair login(String username, String rawPassword) {
        String normalized = username == null ? "" : username.trim();
        if (redisAuthService.isLocked(normalized)) {
            long retryAfter = redisAuthService.getLockTtlSeconds(normalized);
            throw new IllegalStateException("Account temporarily locked. Retry after " + retryAfter + "s");
        }

        AuthUser user = userStore.findByUsername(normalized);
        if (user == null || !user.isEnabled() || !passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            redisAuthService.recordFailedAttempt(normalized);
            throw new IllegalArgumentException("Invalid credentials");
        }

        redisAuthService.clearFailedAttempts(normalized);

        String sessionId = UUID.randomUUID().toString();
        redisAuthService.registerSession(sessionId, user.getId(), SESSION_TTL);

        JwtService.IssuedAccessToken access = jwtService.generateAccessToken(
                user.getId(), user.getRole(), sessionId, user.getTokenVersion()
        );
        String refreshToken = refreshTokenService.issueNewToken(user.getId(), sessionId);

        return new TokenPair(
                access.getToken(),
                access.getExpiresAt(),
                refreshToken,
                Instant.now().plus(SESSION_TTL),
                user.getRole()
        );
    }

    public TokenPair loginAdmin(String username, String rawPassword) {
        String normalized = username == null ? "" : username.trim();
        String lockKey = "ADMIN:" + normalized.toLowerCase();

        if (redisAuthService.isLocked(lockKey)) {
            long retryAfter = redisAuthService.getLockTtlSeconds(lockKey);
            throw new IllegalStateException("Admin account temporarily locked. Retry after " + retryAfter + "s");
        }

        JdbcAdminAuthStore.AdminRecord admin = adminAuthStore.findByUsername(normalized);
        if (admin == null
                || !admin.active
                || admin.passwordHash == null
                || !passwordEncoder.matches(rawPassword, admin.passwordHash)) {
            redisAuthService.recordFailedAttempt(lockKey);
            throw new IllegalArgumentException("Invalid admin credentials");
        }

        redisAuthService.clearFailedAttempts(lockKey);

        String role = (admin.role != null && !admin.role.trim().isEmpty())
                ? admin.role.trim().toUpperCase()
                : "ADMIN";
        String sessionId = UUID.randomUUID().toString();
        redisAuthService.registerSession(sessionId, admin.id, SESSION_TTL);

        JwtService.IssuedAccessToken access = jwtService.generateAccessToken(
                admin.id, role, sessionId, 0
        );
        String refreshToken = refreshTokenService.issueNewToken(admin.id, sessionId);

        return new TokenPair(
                access.getToken(),
                access.getExpiresAt(),
                refreshToken,
                Instant.now().plus(SESSION_TTL),
                role
        );
    }

    public TokenPair refresh(String rawRefreshToken) {
        RefreshTokenService.RotationResult rotated = refreshTokenService.rotate(rawRefreshToken);
        if (!redisAuthService.isSessionActive(rotated.getSessionId())) {
            refreshTokenStore.revokeSession(rotated.getSessionId());
            throw new IllegalStateException("Session expired");
        }

        AuthUser user = userStore.findById(rotated.getUserId());
        String role = "USER";
        int tokenVersion = 0;
        boolean enabled = false;

        if (user != null) {
            role = user.getRole();
            tokenVersion = user.getTokenVersion();
            enabled = user.isEnabled();
        } else {
            JdbcAdminAuthStore.AdminRecord admin = adminAuthStore.findById(rotated.getUserId());
            if (admin != null) {
                role = (admin.role != null && !admin.role.trim().isEmpty())
                        ? admin.role.trim().toUpperCase()
                        : "ADMIN";
                enabled = admin.active;
            }
        }

        if (!enabled) {
            refreshTokenStore.revokeSession(rotated.getSessionId());
            redisAuthService.revokeSession(rotated.getSessionId());
            throw new IllegalStateException("User account inactive");
        }

        redisAuthService.registerSession(rotated.getSessionId(), rotated.getUserId(), SESSION_TTL);

        JwtService.IssuedAccessToken access = jwtService.generateAccessToken(
                rotated.getUserId(), role, rotated.getSessionId(), tokenVersion
        );

        return new TokenPair(
                access.getToken(),
                access.getExpiresAt(),
                rotated.getNewRawRefreshToken(),
                Instant.now().plus(SESSION_TTL),
                role
        );
    }

    public void logout(String bearerToken, String rawRefreshToken) {
        String sessionToRevoke = null;

        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            String jwt = bearerToken.substring(7).trim();
            try {
                Jws<Claims> jws = jwtService.parseAndValidate(jwt);
                Claims claims = jws.getBody();
                DateExpResult expResult = DateExpResult.from(
                        claims.getExpiration() != null ? claims.getExpiration().toInstant() : null
                );
                if (expResult.remaining.compareTo(Duration.ZERO) > 0) {
                    redisAuthService.denyAccessToken(claims.getId(), expResult.remaining);
                }
                Object sidClaim = claims.get("sid");
                if (sidClaim != null) {
                    sessionToRevoke = sidClaim.toString();
                }
            } catch (Exception ignored) {
                // Expired or malformed token during logout
            }
        }

        if (rawRefreshToken != null && !rawRefreshToken.isEmpty()) {
            String hash = jwtService.sha256Hex(rawRefreshToken);
            RefreshTokenService.RefreshTokenRecord rec = refreshTokenStore.findByHash(hash);
            if (rec != null) {
                sessionToRevoke = rec.getSessionId();
                refreshTokenStore.revokeSession(rec.getSessionId());
            }
        }

        if (sessionToRevoke != null && !sessionToRevoke.trim().isEmpty()) {
            redisAuthService.revokeSession(sessionToRevoke);
        }
    }

    private static class DateExpResult {
        final Duration remaining;
        private DateExpResult(Duration remaining) { this.remaining = remaining; }
        static DateExpResult from(Instant exp) {
            if (exp == null) return new DateExpResult(Duration.ZERO);
            return new DateExpResult(Duration.between(Instant.now(), exp));
        }
    }
}