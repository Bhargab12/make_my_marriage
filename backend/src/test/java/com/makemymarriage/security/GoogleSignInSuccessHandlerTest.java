package com.makemymarriage.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import com.makemymarriage.common.WeddingContext;
import com.makemymarriage.membership.MembershipService;
import com.makemymarriage.user.User;
import com.makemymarriage.user.UserService;

class GoogleSignInSuccessHandlerTest {

    private final UserService users = mock(UserService.class);
    private final MembershipService memberships = mock(MembershipService.class);
    private final WeddingContext wedding = mock(WeddingContext.class);
    private final GoogleSignInSuccessHandler handler = new GoogleSignInSuccessHandler(users, memberships, wedding);

    private final ObjectId weddingId = new ObjectId();
    private final ObjectId userId = new ObjectId();

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    private static OAuth2AuthenticationToken google(boolean emailVerified) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", "google-123");
        claims.put("email", "Priya@Example.com");
        claims.put("email_verified", emailVerified);
        claims.put("name", "Priya Sharma");
        claims.put("picture", "https://example.com/p.jpg");
        OidcIdToken token = new OidcIdToken("token", Instant.now(), Instant.now().plusSeconds(60), claims);
        DefaultOidcUser user = new DefaultOidcUser(List.of(), token);
        return new OAuth2AuthenticationToken(user, List.of(), "google");
    }

    @Test
    void savesTheUserMatchesTheMembershipAndKeepsOnlyOurUserId() throws Exception {
        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);
        when(user.getEmail()).thenReturn("priya@example.com");
        when(users.recordSignIn("google-123", "Priya@Example.com", "Priya Sharma", "https://example.com/p.jpg"))
                .thenReturn(user);
        when(wedding.currentWeddingId()).thenReturn(weddingId);

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        handler.onAuthenticationSuccess(request, response, google(true));

        verify(memberships).matchAtSignIn(weddingId, userId, "priya@example.com");
        assertThat(response.getRedirectedUrl()).isEqualTo("/");
        SecurityContext saved = (SecurityContext) request.getSession()
                .getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY);
        assertThat(saved.getAuthentication().getPrincipal()).isEqualTo(new SignedInUser(userId.toHexString()));
        assertThat(saved.getAuthentication().getAuthorities()).isEmpty();
    }

    @Test
    void aDatabaseFailureLeavesNothingFromGoogleInTheSession() throws Exception {
        when(users.recordSignIn(any(), any(), any(), any())).thenThrow(new IllegalStateException("database down"));
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpSession session = new MockHttpSession();
        request.setSession(session);
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationSuccess(request, response, google(true));

        assertThat(response.getRedirectedUrl()).isEqualTo("/sign-in?error");
        assertThat(session.isInvalid()).isTrue();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void refusesAnUnverifiedEmail() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        handler.onAuthenticationSuccess(request, response, google(false));

        verify(users, never()).recordSignIn(any(), any(), any(), any());
        assertThat(response.getRedirectedUrl()).isEqualTo("/sign-in?error");
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }
}
