package com.example.backend.repository.mongo.usercredits;


import com.example.backend.domain.UserCredits;
import com.example.backend.mapper.UserCreditsMapper;
import com.example.backend.repository.UserCreditsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MongoUserCreditsRepository implements UserCreditsRepository {

    private final MongoUserCreditsJpaRepository repo;
    private final UserCreditsMapper mapper;


    @Override
    public Optional<UserCredits> findByClerkId(String clerkId) {
        return repo.findByClerkId(clerkId).map(mapper::toDomain);
    }

    @Override
    public UserCredits save(UserCredits credits) {
        return mapper.toDomain(repo.save(mapper.toDocument(credits)));
    }
}
