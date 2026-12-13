package com.makemymarriage.membership;

import java.util.Optional;

import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.makemymarriage.common.Emails;

@Service
public class MembershipService {

    private static final Logger log = LoggerFactory.getLogger(MembershipService.class);

    private final MembershipRepository memberships;

    MembershipService(MembershipRepository memberships) {
        this.memberships = memberships;
    }

    /** Creates the admin's membership for ADMIN_EMAIL if there is none for that email. */
    public void ensureAdmin(ObjectId weddingId, String adminEmail) {
        String email = Emails.normalize(adminEmail);
        if (memberships.findByWeddingIdAndEmail(weddingId, email).isPresent()) {
            return;
        }
        memberships.save(new Membership(weddingId, email, Role.ADMIN, MembershipStatus.APPROVED,
                MembershipSource.ADMIN_EMAIL));
        log.info("Created the admin membership from ADMIN_EMAIL");
    }

    /**
     * Runs at every sign-in (database design, "Matching at sign-in"): a membership
     * already made for this email, by the admin or for ADMIN_EMAIL, is linked to the user.
     * Matching pre-added guests by the guest list's email arrives with the guest list.
     */
    public void matchAtSignIn(ObjectId weddingId, ObjectId userId, String email) {
        memberships.findByWeddingIdAndEmail(weddingId, Emails.normalize(email)).ifPresent(m -> {
            if (!userId.equals(m.getUserId())) {
                m.linkUser(userId);
                memberships.save(m);
            }
        });
    }

    public Optional<Membership> findForUser(ObjectId weddingId, ObjectId userId) {
        return memberships.findByWeddingIdAndUserId(weddingId, userId);
    }
}
