package com.example.backend.service;

import com.example.backend.domain.ProfileDomain;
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
        ProfileDomain profileDomain = profileMapper.toNewDomain(profileDTO);
        profileDomain.setCredits(5);
        profileDomain.setCreatedAt(Instant.now());

        profileDomain = profileRepository.save(profileDomain);
        log.info("Profile saved: id={}, clerkId={}", profileDomain.getId(), profileDomain.getClerkId());
        userCreditsService.createInitialCredits(profileDomain.getClerkId());
        return profileMapper.toDto(profileDomain);
    }

    public ProfileDTO updateProfile(ProfileDTO profileDTO) {
        Optional<ProfileDomain> existingProfileOptional = profileRepository.findByClerkId(profileDTO.getClerkId());

        if (existingProfileOptional.isEmpty()) {
            log.warn("Profile update skipped because no profile was found: clerkId={}", profileDTO.getClerkId());
            return null;
        }

        ProfileDomain existingProfileDomain = existingProfileOptional.get();
        profileMapper.updateDomain(existingProfileDomain, profileDTO);

        ProfileDomain savedProfileDomain = profileRepository.save(existingProfileDomain);
        log.info("Profile updated: id={}, clerkId={}", savedProfileDomain.getId(), savedProfileDomain.getClerkId());
        return profileMapper.toDto(savedProfileDomain);
    }

    public boolean existsByClerkId(String clerkId) {
        return profileRepository.existsByClerkId(clerkId);
    }

    public void deleteProfile(String clerkId) {
        log.info("Deleting profile: clerkId={}", clerkId);
        profileRepository.deleteByClerkId(clerkId);
    }

    public ProfileDomain getCurrentProfileDomain() {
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
