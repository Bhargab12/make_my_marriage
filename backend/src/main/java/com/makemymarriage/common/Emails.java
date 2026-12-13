package com.makemymarriage.common;

import java.util.Locale;

/** Emails are stored and compared in lower case (database design). */
public final class Emails {

    private Emails() {
    }

    public static String normalize(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
