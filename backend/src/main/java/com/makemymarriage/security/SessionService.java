package com.makemymarriage.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.session.web.http.CookieSerializer;
import org.springframework.session.web.http.CookieSerializer.CookieValue;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Session work other packages need. Spring Session writes the SESSION cookie only
 * when the session id changes, so its 30-day max-age would count from sign-in.
 * Re-sending it on GET /api/me, which React calls on every page load, makes the
 * 30 days count from the last visit, matching the session's expiry in MongoDB.
 */
@Service
public class SessionService {

    private final CookieSerializer cookies;

    SessionService(CookieSerializer cookies) {
        this.cookies = cookies;
    }

    public void refresh(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            cookies.writeCookieValue(new CookieValue(request, response, session.getId()));
        }
    }

    /** Ends the session, e.g. when its user no longer exists. */
    public void end(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}
