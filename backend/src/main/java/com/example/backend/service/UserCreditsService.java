package com.example.backend.service;


import com.example.backend.domain.UserCredits;
import com.example.backend.dto.UserCreditsDTO;
import com.example.backend.mapper.UserCreditsMapper;
import com.example.backend.repository.UserCreditsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserCreditsService {

    private final UserCreditsMapper mapper;
    private final UserCreditsRepository userCreditsRepository;


    public UserCreditsDTO createInitialCredits(String clerkId) {
        return mapper.toDto(createInitialCreditsDomain(clerkId));
    }

    public UserCredits getUserCreditsDomain(String clerkId) {
        return userCreditsRepository.findByClerkId(clerkId)
                .orElseGet(() -> createInitialCreditsDomain(clerkId));
    }

    private UserCredits createInitialCreditsDomain(String clerkId) {
        log.info("Creating initial user credits: clerkId={}", clerkId);
        UserCredits userCredits = UserCredits.builder()
                .clerkId(clerkId)
                .credits(5)
                .plan("BASIC")
                .build();

        UserCredits saved = userCreditsRepository.save(userCredits);
        log.info("Initial user credits saved: clerkId={}", saved.getClerkId());
        return saved;
    }
}
