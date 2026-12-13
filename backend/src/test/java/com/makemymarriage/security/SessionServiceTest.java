package com.makemymarriage.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.session.web.http.DefaultCookieSerializer;

class SessionServiceTest {

    private final DefaultCookieSerializer serializer = new DefaultCookieSerializer();
    private final SessionService sessionCookie = new SessionService(serializer);

    @Test
    void refreshResendsTheCookieWithAFreshMaxAge() {
        serializer.setCookieMaxAge(2_592_000);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.getSession();
        MockHttpServletResponse response = new MockHttpServletResponse();

        sessionCookie.refresh(request, response);

        assertThat(response.getHeader("Set-Cookie")).startsWith("SESSION=").contains("Max-Age=2592000");
    }

    @Test
    void refreshDoesNothingWithoutASession() {
        MockHttpServletResponse response = new MockHttpServletResponse();
        sessionCookie.refresh(new MockHttpServletRequest(), response);
        assertThat(response.getHeader("Set-Cookie")).isNull();
    }
}
