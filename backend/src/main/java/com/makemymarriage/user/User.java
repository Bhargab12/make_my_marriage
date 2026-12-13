package com.makemymarriage.user;

import java.time.Instant;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** A Google account that has signed in. Keeps only name, email and picture from Google. */
@Document("users")
public class User {

    @Id
    private ObjectId id;

    @Indexed(unique = true)
    private String googleSub;

    @Indexed
    private String email;

    private String name;
    private String pictureUrl;
    private Instant lastLoginAt;

    @CreatedDate
    private Instant createdAt;
    @LastModifiedDate
    private Instant updatedAt;

    protected User() {
    }

    User(String googleSub) {
        this.googleSub = googleSub;
    }

    void recordSignIn(String email, String name, String pictureUrl, Instant at) {
        this.email = email;
        this.name = name;
        this.pictureUrl = pictureUrl;
        this.lastLoginAt = at;
    }

    public ObjectId getId() {
        return id;
    }

    public String getGoogleSub() {
        return googleSub;
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }

    public String getPictureUrl() {
        return pictureUrl;
    }

    public Instant getLastLoginAt() {
        return lastLoginAt;
    }
}
