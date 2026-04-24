package com.example.backend.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@Slf4j
public class ClerkUserService {

    private final RestClient restClient = RestClient.builder()
            .baseUrl("https://api.clerk.com/v1")
            .build();

    @Value("${CLERK_SECRET_KEY:}")
    private String clerkSecretKey;

    public void deleteUser(String clerkId) {
        if (clerkSecretKey == null || clerkSecretKey.isBlank()) {
            throw new IllegalStateException("clerk.secret-key must be set to delete Clerk users");
        }

        log.info("Deleting Clerk user: clerkId={}", clerkId);
        restClient.delete()
                .uri("/users/{userId}", clerkId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + clerkSecretKey)
                .retrieve()
                .toBodilessEntity();
    }
}
