package com.makemymarriage.user;

import org.bson.types.ObjectId;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.makemymarriage.common.WeddingContext;
import com.makemymarriage.membership.Membership;
import com.makemymarriage.membership.MembershipService;
import com.makemymarriage.security.SessionService;
import com.makemymarriage.security.SignedInUser;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
public class MeController {

    private final UserService users;
    private final MembershipService memberships;
    private final WeddingContext wedding;
    private final SessionService sessions;

    MeController(UserService users, MembershipService memberships, WeddingContext wedding,
            SessionService sessions) {
        this.users = users;
        this.memberships = memberships;
        this.wedding = wedding;
        this.sessions = sessions;
    }

    /**
     * Who is signed in and whether they are approved; user and membership are null
     * for a signed-out visitor. The React app calls this first on every page load.
     * Reading the CSRF token here makes Spring Security set the XSRF-TOKEN cookie
     * that later writes copy into X-XSRF-TOKEN. It also re-sends the session cookie,
     * so a signed-in user stays signed in for 30 days after their last visit.
     */
    @GetMapping("/api/me")
    MeResponse me(@AuthenticationPrincipal SignedInUser principal, CsrfToken csrf, HttpServletRequest request,
            HttpServletResponse response) {
        csrf.getToken();
        if (principal == null) {
            return new MeResponse(null, null);
        }
        ObjectId userId = new ObjectId(principal.userId());
        User user = users.findById(userId).orElse(null);
        if (user == null) {
            // The user was deleted (privacy request, database reset): treat as signed out.
            sessions.end(request);
            return new MeResponse(null, null);
        }
        sessions.refresh(request, response);
        Membership membership = memberships.findForUser(wedding.currentWeddingId(), userId).orElse(null);
        return MeResponse.of(user, membership);
    }

    record MeResponse(UserView user, MembershipView membership) {

        static MeResponse of(User user, Membership membership) {
            return new MeResponse(
                    new UserView(user.getId().toHexString(), user.getName(), user.getEmail(), user.getPictureUrl()),
                    membership == null ? null : MembershipView.of(membership));
        }
    }

    record UserView(String id, String name, String email, String pictureUrl) {
    }

    record MembershipView(String id, String role, String status, String guestId) {

        static MembershipView of(Membership m) {
            return new MembershipView(m.getId().toHexString(), m.getRole().name(), m.getStatus().name(),
                    m.getGuestId() == null ? null : m.getGuestId().toHexString());
        }
    }
}
