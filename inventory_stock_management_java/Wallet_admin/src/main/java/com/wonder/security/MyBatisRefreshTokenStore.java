package com.wonder.security;

import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class MyBatisRefreshTokenStore implements RefreshTokenService.RefreshTokenStore {


    private final Map<String, RefreshTokenService.RefreshTokenRecord> byHash = new ConcurrentHashMap<>();

    @Override
    public RefreshTokenService.RefreshTokenRecord findByHash(String tokenHash) {
        return byHash.get(tokenHash);
    }

    @Override
    public void insert(Long userId, String sessionId, String tokenHash, Instant expiresAt) {
        RefreshTokenService.RefreshTokenRecord rec = new RefreshTokenService.RefreshTokenRecord(
                System.nanoTime(),
                userId,
                sessionId,
                tokenHash,
                expiresAt,
                false,
                false
        );
        byHash.put(tokenHash, rec);
    }

    @Override
    public void markReplaced(Long tokenId, String replacedByHash) {
        byHash.replaceAll((k, v) -> v.getId().equals(tokenId)
                ? new RefreshTokenService.RefreshTokenRecord(
                v.getId(), v.getUserId(), v.getSessionId(), v.getTokenHash(),
                v.getExpiresAt(), v.isRevoked(), true)
                : v);
    }

    @Override
    public void revokeSession(String sessionId) {
        byHash.replaceAll((k, v) -> v.getSessionId().equals(sessionId)
                ? new RefreshTokenService.RefreshTokenRecord(
                v.getId(), v.getUserId(), v.getSessionId(), v.getTokenHash(),
                v.getExpiresAt(), true, v.isReplaced())
                : v);
    }
}