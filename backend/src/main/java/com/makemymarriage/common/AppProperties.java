package com.makemymarriage.common;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Settings under {@code app.*} in application.yml.
 *
 * @param adminEmail the Google email that becomes the admin (env ADMIN_EMAIL)
 * @param baseUrl the site's address, used to build invite links (env APP_BASE_URL)
 */
@ConfigurationProperties("app")
public record AppProperties(String adminEmail, String baseUrl) {
}
