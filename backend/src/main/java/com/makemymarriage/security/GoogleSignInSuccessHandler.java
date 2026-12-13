package com.makemymarriage.security;

import java.io.IOException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;

import com.makemymarriage.common.WeddingContext;
import com.makemymarriage.membership.MembershipService;
import com.makemymarriage.user.User;
import com.makemymarriage.user.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Runs after Google sends the user back. Saves the user, matches them to a
 * membership by email, then swaps Google's authentication for a {@link SignedInUser}
 * holding only our user id, and sends the browser to the home page, where React
 * asks GET /api/me what to show.
 */
@Component
class GoogleSignInSuccessHandler implements AuthenticationSuccessHandler {

    private static final Logger log = LoggerFactory.getLogger(GoogleSignInSuccessHandler.class);

    private final UserService users;
    private final MembershipService memberships;
    private final WeddingContext wedding;
    private final SecurityContextRepository contextRepository = new HttpSessionSecurityContextRepository();

    GoogleSignInSuccessHandler(UserService users, MembershipService memberships, WeddingContext wedding) {
        this.users = users;
        this.memberships = memberships;
        this.wedding = wedding;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException {
        OidcUser google = (OidcUser) authentication.getPrincipal();

        // Memberships are matched by email, so the email must be one Google has verified.
        if (!Boolean.TRUE.equals(google.getEmailVerified()) || google.getEmail() == null) {
            log.warn("Refused a Google sign-in without a verified email");
            SecurityContextHolder.clearContext();
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect("/sign-in?error");
            return;
        }

        User user = users.recordSignIn(google.getSubject(), google.getEmail(), google.getFullName(),
                google.getPicture());
        memberships.matchAtSignIn(wedding.currentWeddingId(), user.getId(), user.getEmail());

        SignedInUser principal = new SignedInUser(user.getId().toHexString());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(principal, null, List.of()));
        SecurityContextHolder.setContext(context);
        contextRepository.saveContext(context, request, response);

        response.sendRedirect("/");
    }
}
