package com.wonder.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collection;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RedisAuthService {

    private static final String TOKEN_PREFIX = "app:auth:token:";
    private static final String USER_TOKENS_PREFIX = "app:auth:user_tokens:";
    private static final String SESSION_PREFIX = "app:auth:session:";

    private final StringRedisTemplate redisTemplate;
    private final int maxFailedAttempts;
    private final Duration lockoutDuration;

    public RedisAuthService(
            StringRedisTemplate redisTemplate,
            @Value("${auth.lockout.max-attempts:5}") int maxFailedAttempts,
            @Value("${auth.lockout.duration-minutes:15}") long lockoutMinutes
    ) {
        this.redisTemplate = redisTemplate;
        this.maxFailedAttempts = maxFailedAttempts;
        this.lockoutDuration = Duration.ofMinutes(lockoutMinutes);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String normalizeToken(String token) {
        if (token == null) {
            return null;
        }
        String cleaned = token.trim();
        if (cleaned.regionMatches(true, 0, "Bearer ", 0, 7)) {
            cleaned = cleaned.substring(7).trim();
        }
        return cleaned.isEmpty() ? null : cleaned;
    }

    private String failKey(String principal) {
        return "auth:fail:" + principal.trim().toLowerCase(Locale.ROOT);
    }

    private String lockKey(String principal) {
        return "auth:lock:" + principal.trim().toLowerCase(Locale.ROOT);
    }

    private String denyKey(String jti) {
        return "auth:deny:" + jti.trim();
    }

    private String tokenKey(String token) {
        return TOKEN_PREFIX + token;
    }

    private String userTokensKey(Long userId) {
        return USER_TOKENS_PREFIX + userId;
    }

    private String sessionKey(String sessionId) {
        return SESSION_PREFIX + sessionId.trim();
    }

    public void registerSession(String sessionId, Long userId, Duration ttl) {
        if (isBlank(sessionId) || userId == null) {
            return;
        }
        String key = sessionKey(sessionId);
        if (ttl != null && !ttl.isZero() && !ttl.isNegative()) {
            redisTemplate.opsForValue().set(key, String.valueOf(userId), ttl);
        } else {
            redisTemplate.opsForValue().set(key, String.valueOf(userId), Duration.ofHours(24));
        }
    }

    public boolean isSessionActive(String sessionId) {
        if (isBlank(sessionId)) {
            return false;
        }
        return Boolean.TRUE.equals(redisTemplate.hasKey(sessionKey(sessionId)));
    }

    public void revokeSession(String sessionId) {
        if (isBlank(sessionId)) {
            return;
        }
        redisTemplate.delete(sessionKey(sessionId));
    }

    public boolean isLocked(String principal) {
        if (isBlank(principal)) {
            return false;
        }
        return Boolean.TRUE.equals(redisTemplate.hasKey(lockKey(principal)));
    }

    public long getLockTtlSeconds(String principal) {
        if (isBlank(principal)) {
            return 0L;
        }
        Long ttl = redisTemplate.getExpire(lockKey(principal));
        return ttl != null && ttl > 0 ? ttl : 0L;
    }

    public void recordFailedAttempt(String principal) {
        if (isBlank(principal)) {
            return;
        }
        String fKey = failKey(principal);
        Long attempts = redisTemplate.opsForValue().increment(fKey);
        if (attempts != null && attempts == 1L) {
            redisTemplate.expire(fKey, lockoutDuration);
        }
        if (attempts != null && attempts >= maxFailedAttempts) {
            redisTemplate.opsForValue().set(lockKey(principal), "1", lockoutDuration);
        }
    }

    public void clearFailedAttempts(String principal) {
        if (isBlank(principal)) {
            return;
        }
        redisTemplate.delete(failKey(principal));
        redisTemplate.delete(lockKey(principal));
    }

    public void denyAccessToken(String jti, Duration remainingTtl) {
        if (isBlank(jti) || remainingTtl == null || remainingTtl.isZero() || remainingTtl.isNegative()) {
            return;
        }
        redisTemplate.opsForValue().set(denyKey(jti), "1", remainingTtl);
    }

    public boolean isAccessTokenDenied(String jti) {
        if (isBlank(jti)) {
            return false;
        }
        return Boolean.TRUE.equals(redisTemplate.hasKey(denyKey(jti)));
    }

    public String resolveUserIdByOpaqueToken(String token) {
        String clean = normalizeToken(token);
        if (clean == null) {
            return null;
        }
        return redisTemplate.opsForValue().get(tokenKey(clean));
    }

    public void registerOpaqueToken(Long userId, String token, Duration ttl) {
        String clean = normalizeToken(token);
        if (userId == null || clean == null) {
            return;
        }
        String tKey = tokenKey(clean);
        if (ttl != null && !ttl.isZero() && !ttl.isNegative()) {
            redisTemplate.opsForValue().set(tKey, String.valueOf(userId), ttl);
        } else {
            redisTemplate.opsForValue().set(tKey, String.valueOf(userId));
        }
        registerUserToken(userId, clean, ttl);
    }

    public void registerUserToken(Long userId, String token, Duration ttl) {
        String clean = normalizeToken(token);
        if (userId == null || clean == null) {
            return;
        }
        String uKey = userTokensKey(userId);
        redisTemplate.opsForSet().add(uKey, clean);
        if (ttl != null && !ttl.isZero() && !ttl.isNegative()) {
            redisTemplate.expire(uKey, ttl);
        }
    }

    public void revokeToken(String token) {
        String clean = normalizeToken(token);
        if (clean == null) {
            return;
        }
        String ownerId = redisTemplate.opsForValue().get(tokenKey(clean));
        redisTemplate.delete(tokenKey(clean));
        if (!isBlank(ownerId)) {
            try {
                Long parsedId = Long.parseLong(ownerId.trim());
                redisTemplate.opsForSet().remove(userTokensKey(parsedId), clean);
            } catch (NumberFormatException ignored) {
                // Non-numeric token payload; key is already deleted
            }
        }
    }

    public void revokeUserToken(Long userId, String token) {
        String clean = normalizeToken(token);
        if (clean == null) {
            return;
        }
        String resolvedUserId = userId != null ? String.valueOf(userId) : resolveUserIdByOpaqueToken(clean);
        redisTemplate.delete(tokenKey(clean));
        if (!isBlank(resolvedUserId)) {
            redisTemplate.opsForSet().remove(USER_TOKENS_PREFIX + resolvedUserId, clean);
        }
    }

    public void revokeAllUserTokens(Long userId) {
        if (userId == null) {
            return;
        }
        String uKey = userTokensKey(userId);
        Set<String> tokens = redisTemplate.opsForSet().members(uKey);
        if (tokens != null && !tokens.isEmpty()) {
            Collection<String> keys = tokens.stream()
                    .map(this::normalizeToken)
                    .filter(Objects::nonNull)
                    .map(this::tokenKey)
                    .collect(Collectors.toSet());
            if (!keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
        }
        redisTemplate.delete(uKey);
    }
}