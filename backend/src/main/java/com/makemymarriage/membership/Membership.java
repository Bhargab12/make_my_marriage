package com.makemymarriage.membership;

import java.time.Instant;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

/** Who has which role in a wedding, and whether they are approved. */
@Document("memberships")
@CompoundIndex(name = "wedding_email", def = "{ 'weddingId': 1, 'email': 1 }", unique = true)
@CompoundIndex(name = "wedding_user", def = "{ 'weddingId': 1, 'userId': 1 }", unique = true,
        partialFilter = "{ 'userId': { '$exists': true } }")
@CompoundIndex(name = "wedding_status_created", def = "{ 'weddingId': 1, 'status': 1, 'createdAt': 1 }")
public class Membership {

    @Id
    private ObjectId id;

    private ObjectId weddingId;
    private String email;
    /** Empty until this email first signs in. */
    private ObjectId userId;
    private Role role;
    private MembershipStatus status;
    private MembershipSource source;
    private ObjectId guestId;
    private String familyNote;
    private ObjectId decidedBy;
    private Instant decidedAt;

    @CreatedDate
    private Instant createdAt;
    @LastModifiedDate
    private Instant updatedAt;

    protected Membership() {
    }

    Membership(ObjectId weddingId, String email, Role role, MembershipStatus status, MembershipSource source) {
        this.weddingId = weddingId;
        this.email = email;
        this.role = role;
        this.status = status;
        this.source = source;
    }

    void linkUser(ObjectId userId) {
        this.userId = userId;
    }

    void approve() {
        this.status = MembershipStatus.APPROVED;
    }

    public boolean isApproved() {
        return status == MembershipStatus.APPROVED;
    }

    public ObjectId getId() {
        return id;
    }

    public ObjectId getWeddingId() {
        return weddingId;
    }

    public String getEmail() {
        return email;
    }

    public ObjectId getUserId() {
        return userId;
    }

    public Role getRole() {
        return role;
    }

    public MembershipStatus getStatus() {
        return status;
    }

    public MembershipSource getSource() {
        return source;
    }

    public ObjectId getGuestId() {
        return guestId;
    }

    public String getFamilyNote() {
        return familyNote;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
