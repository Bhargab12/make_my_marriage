package com.makemymarriage.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.session.MapSessionRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import jakarta.servlet.http.Cookie;

import com.makemymarriage.membership.Membership;
import com.makemymarriage.membership.MembershipService;
import com.makemymarriage.membership.MembershipStatus;
import com.makemymarriage.membership.Role;
import com.makemymarriage.user.User;
import com.makemymarriage.user.UserService;
import com.makemymarriage.wedding.WeddingService;

/** The URL rules, error codes, CSRF and logout, with the services mocked (no MongoDB). */
@SpringBootTest(properties = { "app.seed.enabled=false", "spring.data.mongodb.auto-index-creation=false" })
@AutoConfigureMockMvc
@Import(SecurityRulesTest.InMemorySessions.class)
class SecurityRulesTest {

    /** Sessions in memory, so the tests need no MongoDB. */
    @TestConfiguration
    static class InMemorySessions {

        @Bean
        @Primary
        MapSessionRepository inMemorySessionRepository() {
            return new MapSessionRepository(new java.util.concurrent.ConcurrentHashMap<>());
        }
    }

    private static final ObjectId WEDDING = new ObjectId();
    private static final ObjectId USER = new ObjectId();

    @Autowired
    MockMvc mvc;

    @MockitoBean
    WeddingService weddings;
    @MockitoBean
    UserService users;
    @MockitoBean
    MembershipService memberships;

    @BeforeEach
    void setUp() {
        when(weddings.realWeddingId()).thenReturn(WEDDING);
        User user = mock(User.class);
        when(user.getId()).thenReturn(USER);
        when(user.getName()).thenReturn("Priya Sharma");
        when(user.getEmail()).thenReturn("priya@example.com");
        when(users.findById(USER)).thenReturn(Optional.of(user));
        when(memberships.findForUser(any(), any())).thenReturn(Optional.empty());
    }

    private static RequestPostProcessor signedIn() {
        return authentication(
                UsernamePasswordAuthenticationToken.authenticated(new SignedInUser(USER.toHexString()), null, List.of()));
    }

    private void giveMembership(Role role, MembershipStatus status) {
        Membership m = mock(Membership.class);
        when(m.getId()).thenReturn(new ObjectId());
        when(m.getRole()).thenReturn(role);
        when(m.getStatus()).thenReturn(status);
        when(m.isApproved()).thenReturn(status == MembershipStatus.APPROVED);
        when(memberships.findForUser(WEDDING, USER)).thenReturn(Optional.of(m));
    }

    @Test
    void meWithoutSessionSaysNobodyIsSignedIn() throws Exception {
        mvc.perform(get("/api/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user").isEmpty())
                .andExpect(jsonPath("$.membership").isEmpty())
                .andExpect(cookie().exists("XSRF-TOKEN"));
    }

    @Test
    void meForSomeoneWithNoMembershipSetsTheCsrfCookie() throws Exception {
        mvc.perform(get("/api/me").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.id").value(USER.toHexString()))
                .andExpect(jsonPath("$.user.name").value("Priya Sharma"))
                .andExpect(jsonPath("$.membership").isEmpty())
                .andExpect(cookie().exists("XSRF-TOKEN"));
    }

    @Test
    void meForADeletedUserSaysNobodyIsSignedIn() throws Exception {
        when(users.findById(USER)).thenReturn(Optional.empty());
        mvc.perform(get("/api/me").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user").isEmpty());
    }

    @Test
    void wrongMethodKeepsItsStatus() throws Exception {
        giveMembership(Role.ADMIN, MembershipStatus.APPROVED);
        Cookie token = mvc.perform(get("/api/me").with(signedIn()))
                .andReturn().getResponse().getCookie("XSRF-TOKEN");
        mvc.perform(post("/api/me").with(signedIn()).cookie(token).header("X-XSRF-TOKEN", token.getValue()))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }

    @Test
    void refusedAnonymousApiCallsCreateNoSession() throws Exception {
        mvc.perform(get("/api/guests").accept("*/*"))
                .andExpect(status().isUnauthorized())
                .andExpect(result -> assertThat(result.getRequest().getSession(false)).isNull());
    }

    @Test
    void meShowsTheMembership() throws Exception {
        giveMembership(Role.ADMIN, MembershipStatus.APPROVED);
        mvc.perform(get("/api/me").with(signedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.membership.role").value("ADMIN"))
                .andExpect(jsonPath("$.membership.status").value("APPROVED"));
    }

    @Test
    void pendingUserCannotReachOtherApis() throws Exception {
        giveMembership(Role.GUEST, MembershipStatus.PENDING);
        mvc.perform(get("/api/wedding").with(signedIn()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("NOT_APPROVED"));
    }

    @Test
    void userWithoutMembershipCannotReachOtherApis() throws Exception {
        mvc.perform(get("/api/events").with(signedIn()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("NOT_APPROVED"));
    }

    @Test
    void signedOutCallerGetsNotSignedInOnOtherApis() throws Exception {
        mvc.perform(get("/api/events"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("NOT_SIGNED_IN"));
    }

    @Test
    void approvedUserGetsPastTheGate() throws Exception {
        giveMembership(Role.GUEST, MembershipStatus.APPROVED);
        // No /api/wedding handler exists yet, so getting past security means a 404.
        mvc.perform(get("/api/wedding").with(signedIn()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void logoutWithoutCsrfTokenIsRefused() throws Exception {
        mvc.perform(post("/logout").with(signedIn()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("CSRF_INVALID"));
    }

    @Test
    void logoutWithTheCookieTokenInTheHeaderReturnsNoContent() throws Exception {
        // As the browser does it: GET /api/me sets XSRF-TOKEN, the write sends it back.
        Cookie token = mvc.perform(get("/api/me").with(signedIn()))
                .andReturn().getResponse().getCookie("XSRF-TOKEN");
        assertThat(token).isNotNull();

        mvc.perform(post("/logout").with(signedIn()).cookie(token).header("X-XSRF-TOKEN", token.getValue()))
                .andExpect(status().isNoContent());
    }

    @Test
    void googleSignInStartsAtGoogle() throws Exception {
        mvc.perform(get("/oauth2/authorization/google"))
                .andExpect(status().is3xxRedirection())
                .andExpect(result -> assertThat(result.getResponse().getRedirectedUrl())
                        .startsWith("https://accounts.google.com/"));
    }

    @Test
    void pagesDoNotNeedSignIn() throws Exception {
        // No React build in tests, so the page itself is a 404; what matters is
        // that security neither redirects nor refuses it.
        mvc.perform(get("/sign-in"))
                .andExpect(result -> assertThat(result.getResponse().getStatus()).isNotIn(401, 403, 302));
    }
}
