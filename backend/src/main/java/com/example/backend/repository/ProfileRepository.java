package com.example.backend.repository;

import com.example.backend.domain.Profile;

import java.util.Optional;

public interface ProfileRepository {

    Optional<Profile> findByEmail(String email);

    Optional<Profile> findByClerkId(String clerkId);

    boolean existsByClerkId(String clerkId);

    Profile save(Profile profile);

    void deleteByClerkId(String clerkId);
}
