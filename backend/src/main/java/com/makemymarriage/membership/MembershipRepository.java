package com.makemymarriage.membership;

import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

interface MembershipRepository extends MongoRepository<Membership, ObjectId> {

    Optional<Membership> findByWeddingIdAndEmail(ObjectId weddingId, String email);

    Optional<Membership> findByWeddingIdAndUserId(ObjectId weddingId, ObjectId userId);

    Optional<Membership> findFirstByWeddingIdAndRole(ObjectId weddingId, Role role);
}
