package com.example.backend.repository.mongo.usercredits;

import com.example.backend.repository.mongo.document.UserCreditsDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface MongoUserCreditsJpaRepository extends MongoRepository<UserCreditsDocument, String> {
    Optional<UserCreditsDocument> findFirstByClerkIdOrderByIdAsc(String clerkId);

    void deleteByClerkId(String clerkId);
}
