package com.makemymarriage.security;

import java.io.Serializable;

import org.springframework.security.core.AuthenticatedPrincipal;

/**
 * The principal kept in the session after Google sign-in: only our user id.
 * Google's tokens and profile are not kept (privacy rule); name, email and
 * picture live in the users collection.
 */
public record SignedInUser(String userId) implements AuthenticatedPrincipal, Serializable {

    @Override
    public String getName() {
        return userId;
    }
}
