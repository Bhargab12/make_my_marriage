package com.makemymarriage.wedding;

import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

interface WeddingRepository extends MongoRepository<Wedding, ObjectId> {

    Optional<Wedding> findBySlug(String slug);
}
