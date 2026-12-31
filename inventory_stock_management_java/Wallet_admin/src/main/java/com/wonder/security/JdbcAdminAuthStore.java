package com.wonder.security;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class JdbcAdminAuthStore {

    private final JdbcTemplate jdbcTemplate;

    public JdbcAdminAuthStore(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public static class AdminRecord {
        public final Long id;
        public final String email;
        public final String phone;
        public final String fullName;
        public final String passwordHash;
        public final String role;
        public final boolean active;

        public AdminRecord(
                Long id,
                String email,
                String phone,
                String fullName,
                String passwordHash,
                String role,
                boolean active
        ) {
            this.id = id;
            this.email = email;
            this.phone = phone;
            this.fullName = fullName;
            this.passwordHash = passwordHash;
            this.role = role;
            this.active = active;
        }
    }

    public AdminRecord findByUsername(String identifier) {
        String sql = "SELECT id, email, phone, full_name, password_hash, role, status " +
                "FROM sn_admin WHERE email = ? OR phone = ? LIMIT 1";
        List<AdminRecord> rows = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> mapAdmin(rs),
                identifier,
                identifier
        );
        return rows.isEmpty() ? null : rows.get(0);
    }

    public AdminRecord findById(Long id) {
        String sql = "SELECT id, email, phone, full_name, password_hash, role, status " +
                "FROM sn_admin WHERE id = ? LIMIT 1";
        List<AdminRecord> rows = jdbcTemplate.query(sql, (rs, rowNum) -> mapAdmin(rs), id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public boolean existsByEmail(String email) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM sn_admin WHERE email = ?",
                Integer.class,
                email
        );
        return count != null && count > 0;
    }

    public Long insertAdmin(String email, String phone, String fullName, String passwordHash, String role) {
        jdbcTemplate.update(
                "INSERT INTO sn_admin (email, phone, full_name, password_hash, role, status) " +
                        "VALUES (?, ?, ?, ?, ?, 'ACTIVE')",
                email,
                phone,
                fullName,
                passwordHash,
                role
        );
        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }

    private AdminRecord mapAdmin(ResultSet rs) throws SQLException {
        return new AdminRecord(
                rs.getLong("id"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("full_name"),
                rs.getString("password_hash"),
                rs.getString("role"),
                "ACTIVE".equalsIgnoreCase(rs.getString("status"))
        );
    }
}