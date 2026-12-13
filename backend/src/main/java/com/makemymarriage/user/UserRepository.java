package com.makemymarriage.user;

import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

interface UserRepository extends MongoRepository<User, ObjectId> {

    Optional<User> findByGoogleSub(String googleSub);
}
