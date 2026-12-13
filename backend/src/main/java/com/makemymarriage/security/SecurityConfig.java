package com.makemymarriage.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.savedrequest.NullRequestCache;

import com.makemymarriage.common.WeddingContext;
import com.makemymarriage.membership.MembershipService;

/**
 * Google sign-in, sessions, CSRF and the URL rules (system design, "Sign-in,
 * roles and guest approval"). Pages and static files are open: React decides what
 * to show from GET /api/me, and every piece of data comes from an /api route.
 */
@Configuration
@EnableMethodSecurity
class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, GoogleSignInSuccessHandler signInSuccess,
            ApiSecurityErrors errors, MembershipService memberships, WeddingContext wedding) throws Exception {
        http
                .authorizeHttpRequests(rules -> rules
                        .requestMatchers("/api/public/**").permitAll()
                        // Answers signed-out visitors too, with user null.
                        .requestMatchers(HttpMethod.GET, "/api/me").permitAll()
                        // The only other calls an unapproved user may make (API design, approval gate).
                        .requestMatchers(HttpMethod.POST, "/api/join/*").authenticated()
                        .requestMatchers("/api/demo/**").authenticated()
                        .requestMatchers("/api/**").hasAuthority(Authorities.APPROVED)
                        .anyRequest().permitAll())
                .oauth2Login(login -> login
                        .loginPage("/sign-in")
                        .successHandler(signInSuccess)
                        .failureHandler(new SimpleUrlAuthenticationFailureHandler("/sign-in?error"))
                        .authorizedClientRepository(new NoOpAuthorizedClientRepository()))
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
                // XSRF-TOKEN cookie, sent back by React in the X-XSRF-TOKEN header.
                .csrf(csrf -> csrf.spa())
                // Sign-in always lands on "/", so refused requests are not remembered
                // (remembering them would create a session for every anonymous API call).
                .requestCache(cache -> cache.requestCache(new NullRequestCache()))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(errors)
                        .accessDeniedHandler(errors))
                .addFilterBefore(new MembershipAuthoritiesFilter(memberships, wedding), AuthorizationFilter.class);
        return http.build();
    }
}
