package com.wonder.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class RefreshTokenService {

    public static class RefreshTokenRecord {
        private final Long id;
        private final Long userId;
        private final String sessionId;
        private final String tokenHash;
        private final Instant expiresAt;
        private final boolean revoked;
        private final boolean replaced;

        public RefreshTokenRecord(
                Long id,
                Long userId,
                String sessionId,
                String tokenHash,
                Instant expiresAt,
                boolean revoked,
                boolean replaced
        ) {
            this.id = id;
            this.userId = userId;
            this.sessionId = sessionId;
            this.tokenHash = tokenHash;
            this.expiresAt = expiresAt;
            this.revoked = revoked;
            this.replaced = replaced;
        }

        public Long getId() { return id; }
        public Long getUserId() { return userId; }
        public String getSessionId() { return sessionId; }
        public String getTokenHash() { return tokenHash; }
        public Instant getExpiresAt() { return expiresAt; }
        public boolean isRevoked() { return revoked; }
        public boolean isReplaced() { return replaced; }
    }

    public static class RotationResult {
        private final Long userId;
        private final String sessionId;
        private final String newRawRefreshToken;
        private final Instant newExpiresAt;

        public RotationResult(Long userId, String sessionId, String newRawRefreshToken, Instant newExpiresAt) {
            this.userId = userId;
            this.sessionId = sessionId;
            this.newRawRefreshToken = newRawRefreshToken;
            this.newExpiresAt = newExpiresAt;
        }

        public Long getUserId() { return userId; }
        public String getSessionId() { return sessionId; }
        public String getNewRawRefreshToken() { return newRawRefreshToken; }
        public Instant getNewExpiresAt() { return newExpiresAt; }
    }

    public interface RefreshTokenStore {
        RefreshTokenRecord findByHash(String tokenHash);
        void insert(Long userId, String sessionId, String tokenHash, Instant expiresAt);
        void markReplaced(Long tokenId, String replacedByHash);
        void revokeSession(String sessionId);
    }

    private final JwtService jwtService;
    private final RefreshTokenStore store;
    private final long refreshTokenDays;

    public RefreshTokenService(
            JwtService jwtService,
            RefreshTokenStore store,
            @Value("${auth.jwt.refresh-token-days:7}") long refreshTokenDays
    ) {
        this.jwtService = jwtService;
        this.store = store;
        this.refreshTokenDays = refreshTokenDays;
    }

    public String issueNewToken(Long userId, String sessionId) {
        String raw = jwtService.generateOpaqueRefreshToken();
        String hash = jwtService.sha256Hex(raw);
        Instant expiresAt = Instant.now().plus(refreshTokenDays, ChronoUnit.DAYS);
        store.insert(userId, sessionId, hash, expiresAt);
        return raw;
    }

    public RotationResult rotate(String rawRefreshToken) {
        String hash = jwtService.sha256Hex(rawRefreshToken);
        RefreshTokenRecord existing = store.findByHash(hash);
        if (existing == null) {
            throw new IllegalArgumentException("Invalid refresh token");
        }

        if (existing.isRevoked() || existing.isReplaced()) {
            store.revokeSession(existing.getSessionId());
            throw new IllegalStateException("Refresh token reuse detected; session revoked");
        }

        if (Instant.now().isAfter(existing.getExpiresAt())) {
            store.revokeSession(existing.getSessionId());
            throw new IllegalStateException("Refresh token expired");
        }

        String nextRaw = jwtService.generateOpaqueRefreshToken();
        String nextHash = jwtService.sha256Hex(nextRaw);
        Instant nextExp = Instant.now().plus(refreshTokenDays, ChronoUnit.DAYS);

        store.markReplaced(existing.getId(), nextHash);
        store.insert(existing.getUserId(), existing.getSessionId(), nextHash, nextExp);

        return new RotationResult(existing.getUserId(), existing.getSessionId(), nextRaw, nextExp);
    }
}