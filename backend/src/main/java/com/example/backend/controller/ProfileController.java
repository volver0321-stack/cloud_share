package com.example.backend.controller;


import com.example.backend.dto.ProfileDTO;
import com.example.backend.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j
public class ProfileController {


    private final ProfileService profileService;

    @PostMapping("/register")
    public ResponseEntity<?> registerProfile(@Valid @RequestBody ProfileDTO profileDTO) {
        log.info("Handling register request: clerkId={}, email={}", profileDTO.getClerkId(), profileDTO.getEmail());
        HttpStatus status = profileService.existsByClerkId(profileDTO.getClerkId()) ? HttpStatus.OK : HttpStatus.CREATED;
        ProfileDTO saveProfile = profileService.createProfile(profileDTO);
        return ResponseEntity.status(status).body(saveProfile);
    }
}
