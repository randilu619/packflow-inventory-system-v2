package com.wonder.security;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Repository
public class JdbcUserAuthStore implements AuthService.UserAuthStore {

    private static final String AUDIT_PREFIX = "app:auth:audit:";
    private static final Duration AUDIT_TTL = Duration.ofDays(7);

    private final JdbcTemplate jdbcTemplate;
    private final StringRedisTemplate redisTemplate;

    public JdbcUserAuthStore(JdbcTemplate jdbcTemplate, StringRedisTemplate redisTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public AuthService.AuthUser findByUsername(String identifier) {
        String sql = "SELECT id, email, phone, password_hash, role " +
                "FROM sn_user WHERE email = ? OR phone = ? LIMIT 1";
        List<AuthService.AuthUser> rows = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {
                    String loginId = rs.getString("email") != null
                            ? rs.getString("email")
                            : rs.getString("phone");
                    return new AuthService.AuthUser(
                            rs.getLong("id"),
                            loginId,
                            rs.getString("password_hash"),
                            rs.getString("role"),
                            0,
                            true
                    );
                },
                identifier,
                identifier
        );
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Override
    public AuthService.AuthUser findById(Long userId) {
        String sql = "SELECT id, email, phone, password_hash, role " +
                "FROM sn_user WHERE id = ? LIMIT 1";
        List<AuthService.AuthUser> rows = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {
                    String loginId = rs.getString("email") != null
                            ? rs.getString("email")
                            : rs.getString("phone");
                    return new AuthService.AuthUser(
                            rs.getLong("id"),
                            loginId,
                            rs.getString("password_hash"),
                            rs.getString("role"),
                            0,
                            true
                    );
                },
                userId
        );
        return rows.isEmpty() ? null : rows.get(0);
    }

    public void recordLoginAudit(
            Long userId,
            String identifierMasked,
            String eventType,
            String ipAddress,
            String userAgent
    ) {
        String key = AUDIT_PREFIX + (userId != null ? userId : "anonymous");
        String safeIp = ipAddress != null ? ipAddress : "unknown";
        String safeUa = userAgent != null ? userAgent : "unknown";
        String entry = Instant.now() + " | " + eventType + " | " + identifierMasked + " | ip=" + safeIp + " | ua=" + safeUa;
        redisTemplate.opsForList().leftPush(key, entry);
        redisTemplate.opsForList().trim(key, 0, 99);
        redisTemplate.expire(key, AUDIT_TTL);
    }
}