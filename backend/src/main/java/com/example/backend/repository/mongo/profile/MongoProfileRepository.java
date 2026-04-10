package com.example.backend.repository.mongo.profile;

import com.example.backend.domain.Profile;
import com.example.backend.mapper.ProfileMapper;
import com.example.backend.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MongoProfileRepository implements ProfileRepository {

    private final MongoProfileJpaRepository repo;
    private final ProfileMapper profileMapper;

    @Override
    public Optional<Profile> findByEmail(String email) {
        return repo.findByEmail(email)
                .map(profileMapper::toDomain);
    }

    @Override
    public Optional<Profile> findByClerkId(String clerkId) {
        return repo.findByClerkId(clerkId)
                .map(profileMapper::toDomain);
    }

    @Override
    public boolean existsByClerkId(String clerkId) {
        return repo.existsByClerkId(clerkId);
    }

    @Override
    public Profile save(Profile profile) {
        return profileMapper.toDomain(repo.save(profileMapper.toDocument(profile)));
    }

    @Override
    public void deleteByClerkId(String clerkId) {
        repo.deleteByClerkId(clerkId);
    }
}
