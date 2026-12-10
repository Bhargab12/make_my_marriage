package com.makemymarriage.common;

import java.io.IOException;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Local development only. The React pages are served by Vite on :5173, not by
 * Spring Boot, so a page opened on :8080 would be a 404. This sends such page
 * requests to the same path on :5173. API, sign-in and actuator paths are left alone,
 * and requests that arrive through the Vite proxy (Host localhost:5173) never match.
 */
@Component
@Profile("local")
public class LocalDevRedirectFilter extends OncePerRequestFilter {

    private static final String FRONTEND = "http://localhost:5173";

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !"GET".equals(request.getMethod())
                || request.getServerPort() != 8080
                || path.startsWith("/api/")
                || path.startsWith("/actuator")
                || path.startsWith("/oauth2/")
                || path.startsWith("/login/")
                || path.startsWith("/error");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String query = request.getQueryString();
        response.sendRedirect(FRONTEND + request.getRequestURI() + (query == null ? "" : "?" + query));
    }
}
