package com.example.backend.service;

import com.example.backend.domain.Profile;
import com.example.backend.dto.ProfileDTO;
import com.example.backend.mapper.ProfileMapper;
import com.example.backend.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProfileService {
    private final ProfileRepository profileRepository;
    private final ProfileMapper profileMapper;
    private final UserCreditsService userCreditsService;

    public ProfileDTO createProfile(ProfileDTO profileDTO) {
        if (profileRepository.existsByClerkId(profileDTO.getClerkId())) {
            log.info("Profile already exists, updating instead: clerkId={}", profileDTO.getClerkId());
            return updateProfile(profileDTO);
        }

        log.info("Creating profile: clerkId={}, email={}", profileDTO.getClerkId(), profileDTO.getEmail());
        Profile profile = profileMapper.toNewDomain(profileDTO);
        profile.setCredits(5);
        profile.setCreatedAt(Instant.now());

        profile = profileRepository.save(profile);
        log.info("Profile saved: id={}, clerkId={}", profile.getId(), profile.getClerkId());
        userCreditsService.createInitialCredits(profile.getClerkId());
        return profileMapper.toDto(profile);
    }

    public ProfileDTO updateProfile(ProfileDTO profileDTO) {
        Optional<Profile> existingProfileOptional = profileRepository.findByClerkId(profileDTO.getClerkId());

        if (existingProfileOptional.isEmpty()) {
            log.warn("Profile update skipped because no profile was found: clerkId={}", profileDTO.getClerkId());
            return null;
        }

        Profile existingProfile = existingProfileOptional.get();
        profileMapper.updateDomain(existingProfile, profileDTO);

        Profile savedProfile = profileRepository.save(existingProfile);
        log.info("Profile updated: id={}, clerkId={}", savedProfile.getId(), savedProfile.getClerkId());
        return profileMapper.toDto(savedProfile);
    }

    public boolean existsByClerkId(String clerkId) {
        return profileRepository.existsByClerkId(clerkId);
    }

    public void deleteProfile(String clerkId) {
        log.info("Deleting profile: clerkId={}", clerkId);
        profileRepository.deleteByClerkId(clerkId);
    }

    public Profile getCurrentProfileDomain() {
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            throw new UsernameNotFoundException("User not authenticated");
        }

        String clerkId = SecurityContextHolder.getContext().getAuthentication().getName();

        return profileRepository.findByClerkId(clerkId)
                .orElseThrow(() -> new UsernameNotFoundException("Profile not found: " + clerkId));
    }

    public ProfileDTO getCurrentProfile() {
        return profileMapper.toDto(getCurrentProfileDomain());
    }
}
