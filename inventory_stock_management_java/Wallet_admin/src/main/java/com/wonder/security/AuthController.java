package com.wonder.security;

import io.jsonwebtoken.Claims;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.HashMap;
import java.util.Map;

@RestController("securityAuthController")
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final JdbcUserAuthStore userAuthStore;
    private final RedisAuthService redisAuthService;
    private final JwtService jwtService;

    public AuthController(
            AuthService authService,
            JdbcUserAuthStore userAuthStore,
            RedisAuthService redisAuthService,
            JwtService jwtService
    ) {
        this.authService = authService;
        this.userAuthStore = userAuthStore;
        this.redisAuthService = redisAuthService;
        this.jwtService = jwtService;
    }

    public static class LoginRequest {
        @NotBlank
        public String username;
        @NotBlank
        public String password;
    }

    public static class RefreshRequest {
        @NotBlank
        public String refreshToken;
    }

    public static class LogoutRequest {
        public String refreshToken;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        String ip = extractClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        String maskedId = maskIdentifier(request.username);

        try {
            AuthService.TokenPair pair = authService.login(request.username, request.password);
            AuthService.AuthUser user = userAuthStore.findByUsername(request.username.trim());
            userAuthStore.recordLoginAudit(
                    user != null ? user.getId() : null,
                    maskedId,
                    "LOGIN_SUCCESS",
                    ip,
                    userAgent
            );
            return ResponseEntity.ok(toPayload(pair));
        } catch (IllegalStateException ex) {
            userAuthStore.recordLoginAudit(null, maskedId, "LOGIN_LOCKED", ip, userAgent);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(error(ex.getMessage()));
        } catch (IllegalArgumentException ex) {
            userAuthStore.recordLoginAudit(null, maskedId, "LOGIN_FAILED", ip, userAgent);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error(ex.getMessage()));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@Valid @RequestBody RefreshRequest request) {
        try {
            AuthService.TokenPair pair = authService.refresh(request.refreshToken);
            return ResponseEntity.ok(toPayload(pair));
        } catch (IllegalStateException | IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error(ex.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody(required = false) LogoutRequest request,
            HttpServletRequest httpRequest
    ) {
        String refreshToken = request != null ? request.refreshToken : null;
        String rawToken = extractBearerToken(authorization);
        Long userId = resolveUserIdFromToken(rawToken);

        authService.logout(authorization, refreshToken);

        if (rawToken != null) {
            redisAuthService.revokeUserToken(userId, rawToken);
        }

        String maskedId = null;
        if (userId != null) {
            AuthService.AuthUser user = userAuthStore.findById(userId);
            if (user != null) {
                maskedId = maskIdentifier(user.getUsername());
            }
        }

        userAuthStore.recordLoginAudit(
                userId,
                maskedId,
                "LOGOUT",
                extractClientIp(httpRequest),
                httpRequest.getHeader("User-Agent")
        );

        Map<String, Object> body = new HashMap<>();
        body.put("status", "logged_out");
        return ResponseEntity.ok(body);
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

    private String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isEmpty()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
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

    private Map<String, Object> toPayload(AuthService.TokenPair pair) {
        Map<String, Object> body = new HashMap<>();
        body.put("accessToken", pair.getAccessToken());
        body.put("accessExpiresAt", pair.getAccessExpiresAt().toString());
        body.put("refreshToken", pair.getRefreshToken());
        body.put("refreshExpiresAt", pair.getRefreshExpiresAt().toString());
        body.put("role", pair.getRole());
        body.put("tokenType", "Bearer");
        return body;
    }

    private Map<String, Object> error(String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("error", message);
        return body;
    }
}