package com.makemymarriage.security;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.session.config.annotation.web.http.EnableSpringHttpSession;

/**
 * Spring Session with sessions stored in MongoDB. Spring Boot applies the
 * server.servlet.session.cookie settings (HttpOnly, Secure, SameSite=Lax, 30 days)
 * to the SESSION cookie.
 */
@Configuration
@EnableSpringHttpSession
class SessionConfig {

    @Bean
    MongoSessionRepository sessionRepository(MongoOperations mongo,
            @Value("${server.servlet.session.timeout}") Duration timeout) {
        return new MongoSessionRepository(mongo, timeout);
    }
}
