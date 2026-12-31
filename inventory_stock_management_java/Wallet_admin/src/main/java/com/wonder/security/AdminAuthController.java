package com.wonder.security;

import io.jsonwebtoken.Claims;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@RestController("adminPortalAuthController")
@RequestMapping("/admin/auth")
public class AdminAuthController {

    private static final Set<String> ALLOWED_ROLES =
            Collections.unmodifiableSet(new HashSet<>(Arrays.asList("ADMIN", "MANAGER")));

    private final AuthService authService;
    private final JdbcAdminAuthStore adminAuthStore;
    private final JdbcUserAuthStore userAuthStore;
    private final PasswordEncoder passwordEncoder;
    private final RedisAuthService redisAuthService;
    private final JwtService jwtService;

    public AdminAuthController(
            AuthService authService,
            JdbcAdminAuthStore adminAuthStore,
            JdbcUserAuthStore userAuthStore,
            PasswordEncoder passwordEncoder,
            RedisAuthService redisAuthService,
            JwtService jwtService
    ) {
        this.authService = authService;
        this.adminAuthStore = adminAuthStore;
        this.userAuthStore = userAuthStore;
        this.passwordEncoder = passwordEncoder;
        this.redisAuthService = redisAuthService;
        this.jwtService = jwtService;
    }

    public static class RegisterRequest {
        public String fullName;
        @Email @NotBlank
        public String email;
        public String phone;
        @NotBlank
        public String password;
        public String role;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        String email = req.email.trim().toLowerCase();
        if (adminAuthStore.existsByEmail(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(mapOf("error", "Admin email already exists"));
        }
        String role = (req.role != null && ALLOWED_ROLES.contains(req.role.trim().toUpperCase()))
                ? req.role.trim().toUpperCase()
                : "ADMIN";
        String phone = (req.phone != null && !req.phone.trim().isEmpty()) ? req.phone.trim() : null;
        String fullName = (req.fullName != null && !req.fullName.trim().isEmpty()) ? req.fullName.trim() : null;

        Long id = adminAuthStore.insertAdmin(
                email,
                phone,
                fullName,
                passwordEncoder.encode(req.password),
                role
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapOf("id", id, "email", email, "role", role));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody AuthController.LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        String ip = extractClientIp(httpRequest);
        String ua = httpRequest.getHeader("User-Agent");
        String username = request.username.trim();
        String maskedId = maskIdentifier(username);
        try {
            AuthService.TokenPair pair = authService.loginAdmin(username, request.password);
            JdbcAdminAuthStore.AdminRecord admin = adminAuthStore.findByUsername(username);
            userAuthStore.recordLoginAudit(
                    admin != null ? admin.id : null,
                    maskedId,
                    "ADMIN_LOGIN_SUCCESS",
                    ip,
                    ua
            );
            return ResponseEntity.ok(buildTokenResponse(pair));
        } catch (IllegalStateException ex) {
            userAuthStore.recordLoginAudit(null, maskedId, "ADMIN_LOGIN_LOCKED", ip, ua);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(mapOf("error", ex.getMessage()));
        } catch (IllegalArgumentException ex) {
            userAuthStore.recordLoginAudit(null, maskedId, "ADMIN_LOGIN_FAILED", ip, ua);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(mapOf("error", ex.getMessage()));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@Valid @RequestBody AuthController.RefreshRequest request) {
        try {
            AuthService.TokenPair pair = authService.refresh(request.refreshToken);
            return ResponseEntity.ok(buildTokenResponse(pair));
        } catch (IllegalStateException | IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(mapOf("error", ex.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody(required = false) AuthController.LogoutRequest request,
            HttpServletRequest httpRequest
    ) {
        String rawToken = extractBearerToken(authorization);
        Long userId = resolveUserIdFromToken(rawToken);

        authService.logout(authorization, request != null ? request.refreshToken : null);

        if (rawToken != null) {
            redisAuthService.revokeUserToken(userId, rawToken);
        }

        String maskedId = null;
        if (userId != null) {
            JdbcAdminAuthStore.AdminRecord admin = adminAuthStore.findById(userId);
            if (admin != null && admin.email != null) {
                maskedId = maskIdentifier(admin.email);
            } else {
                AuthService.AuthUser user = userAuthStore.findById(userId);
                if (user != null) {
                    maskedId = maskIdentifier(user.getUsername());
                }
            }
        }

        userAuthStore.recordLoginAudit(
                userId,
                maskedId,
                "ADMIN_LOGOUT",
                extractClientIp(httpRequest),
                httpRequest.getHeader("User-Agent")
        );
        return ResponseEntity.ok(mapOf("status", "logged_out"));
    }

    private String extractBearerToken(String authorization) {
        if (authorization == null) {
            return null;
        }
        String trimmed = authorization.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.regionMatches(true, 0, "Bearer ", 0, 7)) {
            trimmed = trimmed.substring(7).trim();
        }
        return trimmed.isEmpty() ? null : trimmed;
    }

    private Long resolveUserIdFromToken(String token) {
        if (token == null) {
            return null;
        }
        String opaqueUserId = redisAuthService.resolveUserIdByOpaqueToken(token);
        if (opaqueUserId != null && !opaqueUserId.trim().isEmpty()) {
            try {
                return Long.parseLong(opaqueUserId.trim());
            } catch (NumberFormatException ignored) {
                // Fall through to JWT parsing
            }
        }
        try {
            if (jwtService != null) {
                Claims claims = jwtService.parseAndValidate(token).getBody();
                String subject = claims.getSubject();
                if (subject != null && !subject.trim().isEmpty()) {
                    return Long.parseLong(subject.trim());
                }
            }
        } catch (Exception ignored) {
            // Non-JWT or expired token during logout
        }
        return null;
    }

    private String maskIdentifier(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        int at = trimmed.indexOf('@');
        if (at > 1) {
            return trimmed.charAt(0) + "***" + trimmed.substring(at);
        }
        return trimmed.length() <= 2 ? "**" : trimmed.substring(0, 2) + "***";
    }

    private Map<String, Object> buildTokenResponse(AuthService.TokenPair pair) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("accessToken", pair.getAccessToken());
        body.put("accessExpiresAt", pair.getAccessExpiresAt().toString());
        body.put("refreshToken", pair.getRefreshToken());
        body.put("refreshExpiresAt", pair.getRefreshExpiresAt().toString());
        body.put("role", pair.getRole());
        body.put("accountType", "ADMIN");
        body.put("tokenType", "Bearer");
        return body;
    }

    private Map<String, Object> mapOf(Object... kv) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            map.put(String.valueOf(kv[i]), kv[i + 1]);
        }
        return map;
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        return (forwarded != null && !forwarded.isEmpty()) ? forwarded.split(",")[0].trim() : request.getRemoteAddr();
    }
}