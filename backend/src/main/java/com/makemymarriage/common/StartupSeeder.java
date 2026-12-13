package com.makemymarriage.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.makemymarriage.membership.MembershipService;
import com.makemymarriage.wedding.WeddingService;

/**
 * On start, creates what the database design's seeding rules ask for, if it is
 * missing: the real and demo weddings and the admin membership from ADMIN_EMAIL.
 * Later phases add the real wedding's events, the starter checklist and the demo data.
 * Tests turn it off with app.seed.enabled=false, so they need no MongoDB.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class StartupSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(StartupSeeder.class);

    private final WeddingService weddings;
    private final MembershipService memberships;
    private final AppProperties app;

    public StartupSeeder(WeddingService weddings, MembershipService memberships, AppProperties app) {
        this.weddings = weddings;
        this.memberships = memberships;
        this.app = app;
    }

    @Override
    public void run(ApplicationArguments args) {
        weddings.createWeddingsIfMissing();
        if (app.adminEmail() == null || app.adminEmail().isBlank()) {
            log.warn("ADMIN_EMAIL is not set, so nobody will be the admin. Set it in backend/.env.");
            return;
        }
        memberships.ensureAdmin(weddings.realWeddingId(), app.adminEmail());
    }
}
