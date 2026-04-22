package com.example.backend.service;


import com.example.backend.domain.UserCreditsDomain;
import com.example.backend.dto.UserCreditsDTO;
import com.example.backend.mapper.UserCreditsMapper;
import com.example.backend.repository.UserCreditsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserCreditsService {

    private final UserCreditsMapper mapper;
    private final UserCreditsRepository userCreditsRepository;


    public UserCreditsDTO createInitialCredits(String clerkId) {
        return mapper.toDto(createInitialCreditsDomain(clerkId));
    }

    public UserCreditsDomain getUserCreditsDomain() {
        String clerkId = getCurrentClerkId();
        return getUserCreditsDomain(clerkId);
    }

    public UserCreditsDomain getUserCreditsDomain(String clerkId) {
        return userCreditsRepository.findByClerkId(clerkId)
                .orElseGet(() -> createInitialCreditsDomain(clerkId));
    }

    public UserCreditsDTO getUserCredit() {
        return mapper.toDto(getUserCreditsDomain());
    }


    public Boolean hasEnoughCredits(int requireCredits) {
        UserCreditsDomain userCreditsDomain = getUserCreditsDomain();
        return userCreditsDomain.getCredits() >= requireCredits;
    }

    public UserCreditsDomain consumeCredits() {
        return consumeCredits(1);
    }

    public UserCreditsDomain consumeCredits(int creditsToConsume) {
        UserCreditsDomain userCreditsDomain = getUserCreditsDomain();

        if (creditsToConsume <= 0) {
            return userCreditsDomain;
        }

        if (userCreditsDomain.getCredits() < creditsToConsume) {
            return null;
        }

        // review-before-edit: apply the successful upload charge as a single update
        userCreditsDomain.setCredits(userCreditsDomain.getCredits() - creditsToConsume);
        return userCreditsRepository.save(userCreditsDomain);
    }

    public UserCreditsDomain addCredits(String clerkId, int creditsToAdd) {
        UserCreditsDomain userCreditsDomain = getUserCreditsDomain(clerkId);

        if (creditsToAdd <= 0) {
            return userCreditsDomain;
        }

        userCreditsDomain.setCredits(userCreditsDomain.getCredits() + creditsToAdd);
        return userCreditsRepository.save(userCreditsDomain);
    }

    public void deleteUserCredits(String clerkId) {
        log.info("Deleting user credits: clerkId={}", clerkId);
        userCreditsRepository.deleteByClerkId(clerkId);
    }


    private UserCreditsDomain createInitialCreditsDomain(String clerkId) {
        Optional<UserCreditsDomain> existingCredits = userCreditsRepository.findByClerkId(clerkId);
        if (existingCredits.isPresent()) {
            return existingCredits.get();
        }

        log.info("Creating initial user credits: clerkId={}", clerkId);
        UserCreditsDomain userCreditsDomain = UserCreditsDomain.builder()
                .clerkId(clerkId)
                .credits(5)
                .plan("BASIC")
                .build();

        UserCreditsDomain saved = userCreditsRepository.save(userCreditsDomain);
        log.info("Initial user credits saved: clerkId={}", saved.getClerkId());
        return saved;
    }

    private String getCurrentClerkId() {
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            throw new UsernameNotFoundException("User not authenticated");
        }

        // review-before-edit: avoid a service cycle by reading the authenticated clerk id directly
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
