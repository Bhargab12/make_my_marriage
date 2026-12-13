package com.makemymarriage.security;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.makemymarriage.common.WeddingContext;
import com.makemymarriage.membership.MembershipService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Loads the caller's membership once per API request and gives the request its
 * authorities: APPROVED plus ROLE_&lt;role&gt; for an approved member, nothing otherwise.
 * The URL rules then let unapproved users reach only /api/me, /api/join and the
 * demo, and @PreAuthorize rules check roles.
 *
 * <p>The authorities are set on a new security context for this request only, so
 * the session never stores a role: a change made by the admin applies at once.
 * Not a Spring bean, so the servlet container does not run it a second time.
 */
class MembershipAuthoritiesFilter extends OncePerRequestFilter {

    private final MembershipService memberships;
    private final WeddingContext wedding;

    MembershipAuthoritiesFilter(MembershipService memberships, WeddingContext wedding) {
        this.memberships = memberships;
        this.wedding = wedding;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication current = SecurityContextHolder.getContext().getAuthentication();
        if (current != null && current.getPrincipal() instanceof SignedInUser user) {
            List<GrantedAuthority> authorities = new ArrayList<>();
            memberships.findForUser(wedding.currentWeddingId(), new ObjectId(user.userId()))
                    .filter(m -> m.isApproved())
                    .ifPresent(m -> {
                        authorities.add(new SimpleGrantedAuthority(Authorities.APPROVED));
                        authorities.add(new SimpleGrantedAuthority(Authorities.ROLE_PREFIX + m.getRole().name()));
                    });
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(user, null, authorities));
            SecurityContextHolder.setContext(context);
        }
        chain.doFilter(request, response);
    }
}
