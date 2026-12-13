package com.makemymarriage.user;

import java.time.Clock;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import com.makemymarriage.common.Emails;

@Service
public class UserService {

    private final UserRepository users;
    private final Clock clock;

    UserService(UserRepository users, Clock clock) {
        this.users = users;
        this.clock = clock;
    }

    /**
     * Creates or updates the user for a Google account, matched by Google's stable
     * {@code sub}, with the name, email and picture Google sent this time.
     */
    public User recordSignIn(String googleSub, String email, String name, String pictureUrl) {
        User user = users.findByGoogleSub(googleSub).orElseGet(() -> new User(googleSub));
        String displayName = (name == null || name.isBlank()) ? email : name;
        user.recordSignIn(Emails.normalize(email), displayName, pictureUrl, clock.instant());
        return users.save(user);
    }

    public Optional<User> findById(ObjectId id) {
        return users.findById(id);
    }
}
