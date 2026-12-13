package com.makemymarriage.security;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * One sign-in session in the {@code sessions} collection. MongoDB deletes it at
 * {@code expireAt} (TTL index), which moves forward each time the session is used.
 */
@Document("sessions")
class SessionDocument {

    @Id
    String id;
    Instant createdAt;
    Instant lastAccessedAt;
    long maxInactiveSeconds;

    @Indexed(name = "expireAt_ttl", expireAfter = "0s")
    Instant expireAt;

    /** The session's attributes, Java-serialized. */
    byte[] attributes;
}
