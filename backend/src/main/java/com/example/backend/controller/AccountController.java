package com.example.backend.controller;

import com.example.backend.service.ClerkUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j
public class AccountController {

    private final ClerkUserService clerkUserService;

    @DeleteMapping("/account")
    public ResponseEntity<Void> deleteAccount(Authentication authentication) {
        String clerkId = authentication.getName();
        log.info("Handling account deletion request: clerkId={}", clerkId);
        clerkUserService.deleteUser(clerkId);
        return ResponseEntity.noContent().build();
    }
}
