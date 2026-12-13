package com.makemymarriage.membership;

/** How a membership came about (database design, memberships). */
public enum MembershipSource {
    /** The first admin, from the ADMIN_EMAIL setting. */
    ADMIN_EMAIL,
    /** Staff (couple, photographer) the admin added by email. */
    ADDED_BY_ADMIN,
    /** The email was on the guest list, so the guest was approved at sign-in. */
    PRE_ADDED_GUEST,
    /** Joined through the invite link and needed approval. */
    INVITE_LINK
}
