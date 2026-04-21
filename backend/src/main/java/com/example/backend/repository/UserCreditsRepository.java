package com.example.backend.repository;

import com.example.backend.domain.UserCreditsDomain;

import java.util.Optional;

public interface UserCreditsRepository {
    Optional<UserCreditsDomain> findByClerkId(String clerkId);

    UserCreditsDomain save(UserCreditsDomain credits);

    void deleteByClerkId(String clerkId);
}
