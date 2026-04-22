package com.example.backend.repository.mongo.usercredits;


import com.example.backend.domain.UserCreditsDomain;
import com.example.backend.mapper.UserCreditsMapper;
import com.example.backend.repository.UserCreditsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Profile("!aws")
public class MongoUserCreditsRepository implements UserCreditsRepository {

    private final MongoUserCreditsJpaRepository repo;
    private final UserCreditsMapper mapper;


    @Override
    public Optional<UserCreditsDomain> findByClerkId(String clerkId) {
        // review-before-edit: tolerate older local data where initial credits were inserted more than once.
        return repo.findFirstByClerkIdOrderByIdAsc(clerkId).map(mapper::toDomain);
    }

    @Override
    public UserCreditsDomain save(UserCreditsDomain credits) {
        return mapper.toDomain(repo.save(mapper.toDocument(credits)));
    }

    @Override
    public void deleteByClerkId(String clerkId) {
        repo.deleteByClerkId(clerkId);
    }
}
