package com.example.backend.repository.mongo.profile;

import com.example.backend.domain.ProfileDomain;
import com.example.backend.mapper.ProfileMapper;
import com.example.backend.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Profile("!aws")
public class MongoProfileRepository implements ProfileRepository {

    private final MongoProfileJpaRepository repo;
    private final ProfileMapper mapper;

    @Override
    public Optional<ProfileDomain> findByEmail(String email) {
        return repo.findByEmail(email)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<ProfileDomain> findByClerkId(String clerkId) {
        return repo.findByClerkId(clerkId).map(mapper::toDomain);
    }

    @Override
    public boolean existsByClerkId(String clerkId) {
        return repo.existsByClerkId(clerkId);
    }

    @Override
    public ProfileDomain save(ProfileDomain profileDomain) {
        return mapper.toDomain(repo.save(mapper.toDocument(profileDomain)));
    }

    @Override
    public void deleteByClerkId(String clerkId) {
        repo.deleteByClerkId(clerkId);
    }
}
