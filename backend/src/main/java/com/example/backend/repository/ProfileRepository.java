package com.example.backend.repository;

import com.example.backend.domain.ProfileDomain;

import java.util.Optional;

public interface ProfileRepository {

    Optional<ProfileDomain> findByEmail(String email);

    Optional<ProfileDomain> findByClerkId(String clerkId);

    boolean existsByClerkId(String clerkId);

    ProfileDomain save(ProfileDomain profileDomain);

    void deleteByClerkId(String clerkId);
}
