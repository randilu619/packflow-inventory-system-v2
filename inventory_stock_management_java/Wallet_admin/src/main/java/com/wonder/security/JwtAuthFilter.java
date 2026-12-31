package com.wonder.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

public class JwtAuthFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

    private final JwtService jwtService;
    private final RedisAuthService redisAuthService;

    public JwtAuthFilter(JwtService jwtService, RedisAuthService redisAuthService) {
        this.jwtService = jwtService;
        this.redisAuthService = redisAuthService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String uri = request.getRequestURI() != null ? request.getRequestURI() : "";
        String contextPath = request.getContextPath() != null ? request.getContextPath() : "";
        String path = uri.startsWith(contextPath) ? uri.substring(contextPath.length()) : uri;

        return path.startsWith("/api/auth/")
                || path.startsWith("/app/auth/")
                || path.startsWith("/admin/auth/")
                || path.equals("/auth/login")
                || path.equals("/auth/register")
                || path.equals("/auth/refresh")
                || path.equals("/actuator/health");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(7).trim();
        if (token.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }

        // JWT නොවන UUID/opaque tokens සඳහා Redis fallback
        if (token.indexOf('.') < 0) {
            if (tryAuthenticateOpaqueToken(token)) {
                filterChain.doFilter(request, response);
                return;
            }
            SecurityContextHolder.clearContext();
            filterChain.doFilter(request, response);
            return;
        }

        try {
            Jws<Claims> jws = jwtService.parseAndValidate(token);
            Claims claims = jws.getBody();
            String jti = claims.getId();

            if (jti != null && redisAuthService.isAccessTokenDenied(jti)) {
                SecurityContextHolder.clearContext();
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"error\":\"Token revoked\"}");
                return;
            }

            Object sidClaim = claims.get("sid");
            String sid = sidClaim != null ? sidClaim.toString() : null;
            if (sid == null || sid.trim().isEmpty() || !redisAuthService.isSessionActive(sid)) {
                SecurityContextHolder.clearContext();
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"error\":\"Session expired or revoked\"}");
                return;
            }

            String subject = claims.getSubject();
            Object roleClaim = claims.get("role");
            String role = roleClaim != null ? roleClaim.toString() : "USER";
            String normalizedRole = normalizeRole(role);

            List<SimpleGrantedAuthority> authorities =
                    Collections.singletonList(new SimpleGrantedAuthority(normalizedRole));

            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(subject, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(auth);
        } catch (JwtException | IllegalArgumentException ex) {
            log.debug("JWT validation failed for {}: {}", request.getRequestURI(), ex.getMessage());
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }

    private boolean tryAuthenticateOpaqueToken(String token) {
        String userId = redisAuthService.resolveUserIdByOpaqueToken(token);
        if (userId == null || userId.trim().isEmpty()) {
            return false;
        }

        List<SimpleGrantedAuthority> authorities =
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(userId.trim(), null, authorities);
        SecurityContextHolder.getContext().setAuthentication(auth);
        return true;
    }

    private String normalizeRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            return "ROLE_USER";
        }
        String trimmed = role.trim();
        return trimmed.startsWith("ROLE_")
                ? trimmed
                : "ROLE_" + trimmed.toUpperCase().replace(" ", "_");
    }
}