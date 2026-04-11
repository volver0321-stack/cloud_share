package com.example.backend.service;


import com.example.backend.domain.UserCredits;
import com.example.backend.dto.UserCreditsDTO;
import com.example.backend.mapper.UserCreditsMapper;
import com.example.backend.repository.UserCreditsRepository;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserCreditsService {

    private final UserCreditsMapper mapper;
    private final UserCreditsRepository repo;


    public UserCreditsDTO createInitialCredits(String clerkId) {
        log.info("Creating initial user credits: clerkId={}", clerkId);
        UserCredits userCredits = UserCredits.builder()
                .clerkId(clerkId)
                .credits(5)
                .plan("BASIC")
                .build();

        UserCredits saved = repo.save(userCredits);
        log.info("Initial user credits saved: clerkId={}", saved.getClerkId());
        return mapper.toDto(saved);
    }

}
