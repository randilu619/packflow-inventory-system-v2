package com.wonder.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wonder.app.domain.User;
import com.wonder.app.mapper.UserMapper;
import com.wonder.security.RedisAuthService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Duration TOKEN_TTL = Duration.ofHours(12);
    private static final Duration REFRESH_TTL = Duration.ofDays(7);
    private static final Duration AUDIT_TTL = Duration.ofDays(7);

    private static final String TOKEN_PREFIX = "app:auth:token:";
    private static final String REFRESH_PREFIX = "app:auth:refresh:";
    private static final String USER_REFRESH_PREFIX = "app:auth:user_refresh:";
    private static final String AUDIT_PREFIX = "app:auth:audit:";

    private final UserMapper userMapper;
    private final StringRedisTemplate redisTemplate;
    private final RedisAuthService redisAuthService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthController(
            UserMapper userMapper,
            StringRedisTemplate redisTemplate,
            RedisAuthService redisAuthService
    ) {
        this.userMapper = userMapper;
        this.redisTemplate = redisTemplate;
        this.redisAuthService = redisAuthService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        String fullName = str(body.get("fullName")).trim();
        String email = normalizeNull(str(body.get("email")));
        String phone = normalizeNull(str(body.get("phone")));
        String password = str(body.get("password"));
        String role = str(body.get("role")).trim().isEmpty()
                ? "USER"
                : str(body.get("role")).trim();

        if (fullName.isEmpty() || password.length() < 4 || (email == null && phone == null)) {
            return ResponseEntity.badRequest().body(errorMap("Invalid registration details"));
        }

        LambdaQueryWrapper<User> existsQuery = new LambdaQueryWrapper<>();
        if (email != null && phone != null) {
            existsQuery.eq(User::getEmail, email).or().eq(User::getPhone, phone);
        } else if (email != null) {
            existsQuery.eq(User::getEmail, email);
        } else {
            existsQuery.eq(User::getPhone, phone);
        }

        if (userMapper.selectCount(existsQuery) > 0) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(errorMap("Email or phone is already registered"));
        }

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(role);
        user.setStatus("ACTIVE");
        userMapper.insert(user);

        String token = issueToken(user.getId());
        String refreshToken = issueRefreshToken(user.getId());
        writeAuditLog(user.getId(), email != null ? email : phone, "REGISTER_SUCCESS", request);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("token", token);
        res.put("refreshToken", refreshToken);
        res.put("user", toSafeUser(user));
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        String identifier = normalizeNull(str(body.get("identifier")));
        String password = str(body.get("password"));

        if (identifier == null || password.isEmpty()) {
            return ResponseEntity.badRequest().body(errorMap("Identifier and password are required"));
        }

        if (redisAuthService.isLocked(identifier)) {
            long ttl = redisAuthService.getLockTtlSeconds(identifier);
            writeAuditLog(null, identifier, "LOGIN_LOCKED", request);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(errorMap("Account is temporarily locked. Try again in " + ttl + " seconds."));
        }

        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getEmail, identifier)
                        .or()
                        .eq(User::getPhone, identifier)
                        .last("LIMIT 1")
        );

        if (user != null) {
            String status = user.getStatus() == null ? "ACTIVE" : user.getStatus().trim().toUpperCase();
            if ("LOCKED".equals(status) || "DISABLED".equals(status) || "INACTIVE".equals(status)) {
                writeAuditLog(user.getId(), identifier, "LOGIN_BLOCKED_STATUS", request);
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(errorMap("Account is " + status.toLowerCase() + ". Contact administrator."));
            }
        }

        if (user == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            redisAuthService.recordFailedAttempt(identifier);
            writeAuditLog(user != null ? user.getId() : null, identifier, "LOGIN_FAILED", request);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(errorMap("Invalid credentials"));
        }

        redisAuthService.clearFailedAttempts(identifier);

        String token = issueToken(user.getId());
        String refreshToken = issueRefreshToken(user.getId());
        writeAuditLog(user.getId(), identifier, "LOGIN_SUCCESS", request);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("token", token);
        res.put("refreshToken", refreshToken);
        res.put("user", toSafeUser(user));
        return ResponseEntity.ok(res);
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        String rawRefresh = str(body.get("refreshToken")).trim();
        if (rawRefresh.isEmpty()) {
            return ResponseEntity.badRequest().body(errorMap("Refresh token is required"));
        }

        String tokenHash = sha256Hex(rawRefresh);
        String userIdStr = redisTemplate.opsForValue().get(REFRESH_PREFIX + tokenHash);
        if (userIdStr == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorMap("Invalid or expired refresh token"));
        }

        Long userId = Long.parseLong(userIdStr);
        User user = userMapper.selectById(userId);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorMap("User not found"));
        }

        String status = user.getStatus() == null ? "ACTIVE" : user.getStatus().trim().toUpperCase();
        if ("LOCKED".equals(status) || "DISABLED".equals(status) || "INACTIVE".equals(status)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(errorMap("Account is " + status.toLowerCase() + ". Contact administrator."));
        }

        // Delete old refresh token from Redis (rotation + replay protection)
        redisTemplate.delete(REFRESH_PREFIX + tokenHash);
        redisTemplate.opsForSet().remove(USER_REFRESH_PREFIX + userId, tokenHash);

        // Issue new access & refresh tokens in Redis
        String newAccessToken = issueToken(userId);
        String newRefreshToken = issueRefreshToken(userId);

        writeAuditLog(userId, resolveAuditIdentifier(user, userId), "TOKEN_REFRESH", request);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("token", newAccessToken);
        res.put("refreshToken", newRefreshToken);
        res.put("user", toSafeUser(user));
        return ResponseEntity.ok(res);
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        Long userId = resolveUserId(authHeader);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorMap("Unauthorized"));
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorMap("User not found"));
        }
        return ResponseEntity.ok(toSafeUser(user));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody(required = false) Map<String, Object> body,
            HttpServletRequest request
    ) {
        String token = extractBearer(authHeader);
        Long userId = resolveUserId(authHeader);
        if (token != null) {
            redisAuthService.revokeUserToken(userId, token);
            redisTemplate.delete(TOKEN_PREFIX + token);
        }
        if (body != null) {
            String rawRefresh = str(body.get("refreshToken")).trim();
            if (!rawRefresh.isEmpty()) {
                String hash = sha256Hex(rawRefresh);
                redisTemplate.delete(REFRESH_PREFIX + hash);
                if (userId != null) {
                    redisTemplate.opsForSet().remove(USER_REFRESH_PREFIX + userId, hash);
                }
            }
        }
        writeAuditLog(userId, resolveAuditIdentifier(userId), "LOGOUT", request);
        return ResponseEntity.ok(Collections.singletonMap("message", "Logged out"));
    }

    @PostMapping("/logout-all")
    public ResponseEntity<?> logoutAll(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            HttpServletRequest request
    ) {
        Long userId = resolveUserId(authHeader);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorMap("Unauthorized"));
        }
        redisAuthService.revokeAllUserTokens(userId);
        revokeAllRefreshTokensInRedis(userId);
        writeAuditLog(userId, resolveAuditIdentifier(userId), "LOGOUT_ALL", request);
        return ResponseEntity.ok(Collections.singletonMap("message", "Logged out from all active sessions"));
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody Map<String, Object> body,
            HttpServletRequest request
    ) {
        Long userId = resolveUserId(authHeader);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorMap("Unauthorized"));
        }

        String currentPassword = str(body.get("currentPassword"));
        String newPassword = str(body.get("newPassword"));
        if (currentPassword.isEmpty() || newPassword.length() < 6) {
            return ResponseEntity.badRequest().body(errorMap("Invalid password details"));
        }

        User user = userMapper.selectById(userId);
        if (user == null || !passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorMap("Current password is incorrect"));
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
        redisAuthService.revokeAllUserTokens(userId);
        revokeAllRefreshTokensInRedis(userId);
        writeAuditLog(userId, resolveAuditIdentifier(user, userId), "PASSWORD_CHANGED", request);

        return ResponseEntity.ok(Collections.singletonMap(
                "message",
                "Password changed successfully. Please log in again."
        ));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, Object> body) {
        String email = normalizeNull(str(body.get("email")));
        if (email == null) {
            return ResponseEntity.badRequest().body(errorMap("Email is required"));
        }
        return ResponseEntity.ok(Collections.singletonMap(
                "message",
                "If an account with that email exists, a password reset link has been sent."
        ));
    }

    private void revokeAllRefreshTokensInRedis(Long userId) {
        String userRefreshKey = USER_REFRESH_PREFIX + userId;
        Set<String> hashes = redisTemplate.opsForSet().members(userRefreshKey);
        if (hashes != null) {
            for (String h : hashes) {
                if (h != null && !h.isEmpty()) {
                    redisTemplate.delete(REFRESH_PREFIX + h);
                }
            }
        }
        redisTemplate.delete(userRefreshKey);
    }

    private String issueToken(Long userId) {
        String token = UUID.randomUUID().toString();
        redisTemplate.opsForValue().set(TOKEN_PREFIX + token, String.valueOf(userId), TOKEN_TTL);
        redisAuthService.registerUserToken(userId, token, TOKEN_TTL);
        return token;
    }

    private String issueRefreshToken(Long userId) {
        String rawRefresh = UUID.randomUUID().toString() + "-" + UUID.randomUUID();
        String hash = sha256Hex(rawRefresh);
        redisTemplate.opsForValue().set(REFRESH_PREFIX + hash, String.valueOf(userId), REFRESH_TTL);
        String userRefreshKey = USER_REFRESH_PREFIX + userId;
        redisTemplate.opsForSet().add(userRefreshKey, hash);
        redisTemplate.expire(userRefreshKey, REFRESH_TTL);
        return rawRefresh;
    }

    private void writeAuditLog(Long userId, String identifier, String eventType, HttpServletRequest request) {
        try {
            String ip = request != null ? request.getRemoteAddr() : "unknown";
            String logKey = AUDIT_PREFIX + (userId != null ? userId : "anonymous");
            String entry = Instant.now() + " | " + eventType + " | " + maskIdentifier(identifier) + " | ip=" + ip;
            redisTemplate.opsForList().leftPush(logKey, entry);
            redisTemplate.opsForList().trim(logKey, 0, 99);
            redisTemplate.expire(logKey, AUDIT_TTL);
        } catch (Exception ignored) {
        }
    }

    private String resolveAuditIdentifier(Long userId) {
        if (userId == null) return "";
        try {
            User user = userMapper.selectById(userId);
            return resolveAuditIdentifier(user, userId);
        } catch (Exception ignored) {
            return String.valueOf(userId);
        }
    }

    private String resolveAuditIdentifier(User user, Long fallbackUserId) {
        if (user != null) {
            if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
                return user.getEmail();
            }
            if (user.getPhone() != null && !user.getPhone().trim().isEmpty()) {
                return user.getPhone();
            }
        }
        return fallbackUserId != null ? String.valueOf(fallbackUserId) : "";
    }

    private String maskIdentifier(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) return "";
        String s = identifier.trim();
        int at = s.indexOf('@');
        if (at > 1) {
            return s.charAt(0) + "***" + s.substring(at);
        }
        return s.length() <= 2 ? "**" : s.substring(0, 1) + "***" + s.charAt(s.length() - 1);
    }

    private String sha256Hex(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private Long resolveUserId(String authHeader) {
        String token = extractBearer(authHeader);
        if (token == null) return null;
        String val = redisTemplate.opsForValue().get(TOKEN_PREFIX + token);
        if (val == null) return null;
        try {
            return Long.parseLong(val);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String extractBearer(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) return null;
        String token = authHeader.substring(7).trim();
        return token.isEmpty() ? null : token;
    }

    private Map<String, Object> toSafeUser(User user) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", user.getId());
        map.put("fullName", user.getFullName());
        map.put("email", user.getEmail() == null ? "" : user.getEmail());
        map.put("phone", user.getPhone() == null ? "" : user.getPhone());
        map.put("role", user.getRole());
        map.put("status", user.getStatus() == null ? "ACTIVE" : user.getStatus());
        return map;
    }

    private Map<String, Object> errorMap(String message) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("message", message);
        return map;
    }

    private String str(Object val) {
        return val == null ? "" : String.valueOf(val);
    }

    private String normalizeNull(String val) {
        String trimmed = val == null ? "" : val.trim().toLowerCase();
        return trimmed.isEmpty() ? null : trimmed;
    }
}