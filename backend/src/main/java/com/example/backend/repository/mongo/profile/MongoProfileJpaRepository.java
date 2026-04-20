package com.example.backend.repository.mongo.profile;

import com.example.backend.repository.mongo.document.ProfileDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface MongoProfileJpaRepository extends MongoRepository<ProfileDocument, String> {
    Optional<ProfileDocument> findByEmail(String email);

    Optional<ProfileDocument> findByClerkId(String clerkId);

    boolean existsByClerkId(String clerkId);

    void deleteByClerkId(String clerkId);
}
