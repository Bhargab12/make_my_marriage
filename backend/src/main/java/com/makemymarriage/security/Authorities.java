package com.makemymarriage.security;

/** Authority names given per request by {@link MembershipAuthoritiesFilter}. */
public final class Authorities {

    /** The caller has an APPROVED membership in the wedding. */
    public static final String APPROVED = "APPROVED";

    /** Prefix for the role, e.g. ROLE_ADMIN, so @PreAuthorize can use hasRole('ADMIN'). */
    public static final String ROLE_PREFIX = "ROLE_";

    private Authorities() {
    }
}
