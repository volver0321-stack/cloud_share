package com.example.backend.repository;

import com.example.backend.domain.UserCredits;

import java.util.Optional;

public interface UserCreditsRepository {
    Optional<UserCredits> findByClerkId(String clerkId);

    UserCredits save(UserCredits credits);
}
