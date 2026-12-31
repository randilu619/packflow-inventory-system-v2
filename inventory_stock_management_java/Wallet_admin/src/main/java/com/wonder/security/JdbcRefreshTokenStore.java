package com.wonder.security;

import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;

@Repository
@Primary
public class JdbcRefreshTokenStore implements RefreshTokenService.RefreshTokenStore {

    private static final String REFRESH_PREFIX = "app:auth:refresh:";
    private static final String SESSION_PREFIX = "app:auth:session_refresh:";

    private final StringRedisTemplate redisTemplate;

    public JdbcRefreshTokenStore(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public RefreshTokenService.RefreshTokenRecord findByHash(String tokenHash) {
        String val = redisTemplate.opsForValue().get(REFRESH_PREFIX + tokenHash);
        if (val == null || val.isEmpty()) {
            return null;
        }
        String[] parts = val.split("\\|", 3);
        Long userId = Long.parseLong(parts[0]);
        String sessionId = parts.length > 1 ? parts[1] : "";
        Instant expiresAt = parts.length > 2 ? Instant.parse(parts[2]) : Instant.now().plusSeconds(60);
        return new RefreshTokenService.RefreshTokenRecord(
                null,
                userId,
                sessionId,
                tokenHash,
                expiresAt,
                false,
                false
        );
    }

    @Override
    public void insert(Long userId, String sessionId, String tokenHash, Instant expiresAt) {
        Duration ttl = Duration.between(Instant.now(), expiresAt);
        if (ttl.isNegative() || ttl.isZero()) {
            ttl = Duration.ofDays(7);
        }
        String payload = userId + "|" + (sessionId != null ? sessionId : "") + "|" + expiresAt.toString();
        redisTemplate.opsForValue().set(REFRESH_PREFIX + tokenHash, payload, ttl);

        if (sessionId != null && !sessionId.isEmpty()) {
            String sessionKey = SESSION_PREFIX + sessionId;
            redisTemplate.opsForSet().add(sessionKey, tokenHash);
            redisTemplate.expire(sessionKey, ttl);
        }
    }

    @Override
    public void markReplaced(Long tokenId, String replacedByHash) {
        // Rotation handled by deleting old refresh key in service/controller
    }

    @Override
    public void revokeSession(String sessionId) {
        if (sessionId == null || sessionId.isEmpty()) {
            return;
        }
        String sessionKey = SESSION_PREFIX + sessionId;
        Set<String> hashes = redisTemplate.opsForSet().members(sessionKey);
        if (hashes != null) {
            for (String h : hashes) {
                if (h != null && !h.isEmpty()) {
                    redisTemplate.delete(REFRESH_PREFIX + h);
                }
            }
        }
        redisTemplate.delete(sessionKey);
    }
}