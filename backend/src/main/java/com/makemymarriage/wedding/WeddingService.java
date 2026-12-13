package com.makemymarriage.wedding;

import java.security.SecureRandom;
import java.util.Base64;

import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class WeddingService {

    private static final Logger log = LoggerFactory.getLogger(WeddingService.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final WeddingRepository weddings;

    /** The real wedding's id never changes once created, so it is read once. */
    private volatile ObjectId realWeddingId;

    WeddingService(WeddingRepository weddings) {
        this.weddings = weddings;
    }

    /** Creates the real and demo wedding documents if they do not exist yet. */
    public void createWeddingsIfMissing() {
        if (weddings.findBySlug(Wedding.REAL).isEmpty()) {
            weddings.save(new Wedding(Wedding.REAL, null, null, newInviteCode(), false));
            log.info("Created the real wedding");
        }
        if (weddings.findBySlug(Wedding.DEMO).isEmpty()) {
            // The demo's names are made up (PRD, demo wedding). Its events, guests and
            // photos are loaded in the demo phase.
            weddings.save(new Wedding(Wedding.DEMO, "Ananya", "Rahul", newInviteCode(), true));
            log.info("Created the demo wedding");
        }
    }

    public ObjectId realWeddingId() {
        ObjectId id = realWeddingId;
        if (id == null) {
            id = weddings.findBySlug(Wedding.REAL)
                    .orElseThrow(() -> new IllegalStateException("The real wedding has not been created"))
                    .getId();
            realWeddingId = id;
        }
        return id;
    }

    /** 16 random bytes as URL-safe base64: 22 characters, as the database design asks. */
    static String newInviteCode() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
