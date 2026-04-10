package com.example.backend.service;


import com.example.backend.document.UserCreditsDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserCreditsService {
    public UserCreditsDocument createInitialCredits(String clerkId) {
        UserCreditsDocument.builder()
                .clerkId(clerkId)
                .credits(5)
                .plan("BASIC")
                .build();
    }

}
