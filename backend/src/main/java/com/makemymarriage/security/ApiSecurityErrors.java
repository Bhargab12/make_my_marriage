package com.makemymarriage.security;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.stereotype.Component;

import com.makemymarriage.common.ApiError;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.json.JsonMapper;

/** Writes Spring Security's refusals in the API's error format. */
@Component
class ApiSecurityErrors implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final JsonMapper json;

    ApiSecurityErrors(JsonMapper json) {
        this.json = json;
    }

    /** No session: 401 NOT_SIGNED_IN, never a redirect, since only /api paths need sign-in. */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException e)
            throws IOException {
        write(response, HttpStatus.UNAUTHORIZED, new ApiError("NOT_SIGNED_IN", "Please sign in."));
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException e)
            throws IOException {
        if (e instanceof CsrfException) {
            write(response, HttpStatus.FORBIDDEN,
                    new ApiError("CSRF_INVALID", "Your session has expired. Please reload the page."));
        } else if (!isApproved()) {
            write(response, HttpStatus.FORBIDDEN,
                    new ApiError("NOT_APPROVED", "Your access has not been approved yet."));
        } else {
            write(response, HttpStatus.FORBIDDEN, new ApiError("FORBIDDEN", "You do not have access to this."));
        }
    }

    private static boolean isApproved() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> Authorities.APPROVED.equals(a.getAuthority()));
    }

    private void write(HttpServletResponse response, HttpStatus status, ApiError body) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        json.writeValue(response.getOutputStream(), body);
    }
}
