package com.mgt.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    private final ObjectMapper mapper = new ObjectMapper();

    // Public endpoints — filter skip করবে
    private static final List<String> PUBLIC_PATHS = List.of(
        "/api/auth/login",
        "/api/auth/register",
        "/api/auth/refresh",
        "/api/auth/forgot-password",
        "/api/auth/reset-password",
        "/api/notice/active",
        "/uploads/",
        "/api/voter/verify",
        "/api/farmer/g2p/callback",
        "/api/family-card/apply",
        "/api/family-card/check/",
        // "/api/citizen/" সরানো হলো — শুধু GET public, নিচে method-aware check দেখুন
        // PDF download endpoints — filter চলবে কিন্তু token না থাকলে anonymous pass
        "/api/family/generate-pdf/",
        "/api/epi/generate-pdf/",
        "/api/holding-new-registration/generate-pdf/",
        "/api/ownership-transfer/generate-pdf/"
    );

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        String method = request.getMethod();

        if ("OPTIONS".equalsIgnoreCase(method)) return true;

        // /api/auth/profile/{id} — GET only public
        if ("GET".equalsIgnoreCase(method) && path.startsWith("/api/auth/profile/")) return true;

        // /api/citizen/** — GET only public (create/status-update/delete এখনও token লাগবে)
        if ("GET".equalsIgnoreCase(method) && path.startsWith("/api/citizen/")) return true;

        // E-Tender notice listing/detail — GET only public (create/update/delete এখনও token লাগবে)
        // SecurityConfig-এর permitAll() rule-এর সাথে মিল রেখে
        if ("GET".equalsIgnoreCase(method) && (
                path.equals("/api/etender/notice/open") ||
                path.equals("/api/etender/notice/getall") ||
                path.matches("^/api/etender/notice/[^/]+$")
        )) return true;

        // E-Tender bid count/lowest — GET only public
        if ("GET".equalsIgnoreCase(method) && (
                path.startsWith("/api/etender/bid/count/") ||
                path.startsWith("/api/etender/bid/lowest/")
        )) return true;

        // Trade License / Renewal certificate lookup — GET only public
        if ("GET".equalsIgnoreCase(method) && (
                path.startsWith("/api/tradeLicense/certificate/") ||
                path.startsWith("/api/trade-renewal/certificate/")
        )) return true;

        // EPI citizen self-service — register (POST), check/schedule (GET) — token লাগবে না
        if ("POST".equalsIgnoreCase(method) && path.equals("/api/epi/register")) return true;
        if ("GET".equalsIgnoreCase(method) && (
                path.matches("^/api/epi/check/[^/]+$") ||
                path.matches("^/api/epi/schedule/[^/]+$")
        )) return true;

        return PUBLIC_PATHS.stream().anyMatch(path::startsWith);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain
    ) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        // PDF endpoints — token না থাকলে anonymous হিসেবে pass করো
        String reqPath = request.getRequestURI();
        boolean isPdfEndpoint = reqPath.contains("/generate-pdf/");

        if (header == null || !header.startsWith("Bearer ")) {
            if (isPdfEndpoint) {
                chain.doFilter(request, response);
                return;
            }
            sendError(response, HttpServletResponse.SC_UNAUTHORIZED,
                "MISSING_TOKEN", "Authorization token is required.");
            return;
        }

        String token = header.substring(7).trim();

        if (!jwtUtil.isAccessTokenValid(token)) {
            // Expired কিনা আলাদাভাবে জানাই — frontend সেটা দেখে refresh করবে
            sendError(response, HttpServletResponse.SC_UNAUTHORIZED,
                "TOKEN_EXPIRED", "Access token expired or invalid. Please refresh.");
            return;
        }

        try {
            Integer userId = jwtUtil.getUserId(token);
            String role    = jwtUtil.getRole(token);
            String email   = jwtUtil.getEmail(token);

            // Role string থেকে Spring Security authority — space/slash sanitize
            String springRole = "ROLE_" + normalizeRole(role);

            UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(
                    userId, null,
                    List.of(new SimpleGrantedAuthority(springRole))
                );

            SecurityContextHolder.getContext().setAuthentication(auth);

            // Controller-এ request attribute হিসেবে পাওয়া যাবে
            request.setAttribute("userId", userId);
            request.setAttribute("role", role);
            request.setAttribute("email", email);

        } catch (Exception e) {
            sendError(response, HttpServletResponse.SC_UNAUTHORIZED,
                "TOKEN_PARSE_ERROR", "Could not process token.");
            return;
        }

        chain.doFilter(request, response);
    }

    // ─── Role string normalize: "Admin / Municipal Officer" → "Admin_Municipal_Officer"
    private String normalizeRole(String role) {
        if (role == null) return "UNKNOWN";
        return role.trim()
                   .replaceAll("[^a-zA-Z0-9]", "_")
                   .replaceAll("_+", "_")
                   .replaceAll("^_|_$", "");
    }

    private void sendError(HttpServletResponse response, int status, String code, String message)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(
            mapper.writeValueAsString(Map.of("code", code, "message", message))
        );
    }
}
