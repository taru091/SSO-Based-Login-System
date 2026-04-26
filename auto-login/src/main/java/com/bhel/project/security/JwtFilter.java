package com.bhel.project.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Applies JWT validation only to the controller routes that represent protected SSO pages.
 */
@Component
public class JwtFilter extends OncePerRequestFilter {

    private static final Set<String> PROTECTED_PATHS = Set.of(
            "/new/dashboard",
            "/new/hr",
            "/new/reports",
            "/new/internal-dashboard",
            "/new/admin"
    );

    private final JwtUtil jwtUtil;

    public JwtFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    /**
     * Accepts a token from either the Authorization header or a query parameter so browser navigation links
     * can still enter protected controller routes.
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = extractToken(request);
        if (token == null || token.isBlank()) {
            rejectRequest(response, "Missing JWT token");
            return;
        }

        if (jwtUtil.isTokenExpired(token)) {
            rejectRequest(response, "Session expired, login again");
            return;
        }

        if (!jwtUtil.validateToken(token)) {
            rejectRequest(response, "Invalid or expired token");
            return;
        }

        String username = jwtUtil.extractUsername(token);
        if (username == null) {
            rejectRequest(response, "Invalid token payload");
            return;
        }

        String role = jwtUtil.extractRole(token);
        if (role == null || role.isBlank()) {
            rejectRequest(response, "Missing role in token");
            return;
        }

        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            username,
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + role))
                    );
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !PROTECTED_PATHS.contains(request.getServletPath());
    }

    /**
     * Supports both API-style and browser-style token transport.
     */
    private String extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        return request.getParameter("token");
    }

    /**
     * Returns a compact JSON error body because these routes are often opened directly in the browser.
     */
    private void rejectRequest(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write("{\"message\":\"" + message + "\"}");
    }
}
