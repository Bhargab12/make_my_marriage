package com.makemymarriage.wedding;

import java.time.Instant;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** One of the two weddings: the real one ({@code slug: real}) and the demo. */
@Document("weddings")
public class Wedding {

    public static final String REAL = "real";
    public static final String DEMO = "demo";

    @Id
    private ObjectId id;

    @Indexed(unique = true)
    private String slug;

    /** Empty until the admin fills in the couple's names. */
    private String brideName;
    private String groomName;

    @Indexed(unique = true)
    private String inviteCode;

    private Instant rsvpDeadline;
    private boolean galleryShared;
    private Instant galleryUpdatedAt;
    private boolean readOnly;

    @CreatedDate
    private Instant createdAt;
    @LastModifiedDate
    private Instant updatedAt;

    protected Wedding() {
    }

    Wedding(String slug, String brideName, String groomName, String inviteCode, boolean readOnly) {
        this.slug = slug;
        this.brideName = brideName;
        this.groomName = groomName;
        this.inviteCode = inviteCode;
        this.readOnly = readOnly;
    }

    public ObjectId getId() {
        return id;
    }

    public String getSlug() {
        return slug;
    }

    public String getBrideName() {
        return brideName;
    }

    public String getGroomName() {
        return groomName;
    }

    public String getInviteCode() {
        return inviteCode;
    }

    public Instant getRsvpDeadline() {
        return rsvpDeadline;
    }

    public boolean isGalleryShared() {
        return galleryShared;
    }

    public Instant getGalleryUpdatedAt() {
        return galleryUpdatedAt;
    }

    public boolean isReadOnly() {
        return readOnly;
    }
}
