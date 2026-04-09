package com.example.backend.service;

import com.example.backend.domain.Profile;
import com.example.backend.dto.ProfileDTO;
import com.example.backend.mapper.ProfileMapper;
import com.example.backend.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProfileService {
    private final ProfileRepository profileRepository;
    private final ProfileMapper profileMapper;

    public ProfileDTO createProfile(ProfileDTO profileDTO) {
        if (profileRepository.existsByClerkId(profileDTO.getClerkId())) {
            return updateProfile(profileDTO);
        }

        Profile profile = profileMapper.toNewDomain(profileDTO);
        profile.setCredits(5);
        profile.setCreatedAt(Instant.now());

        profile = profileRepository.save(profile);
        return profileMapper.toDto(profile);
    }

    public ProfileDTO updateProfile(ProfileDTO profileDTO) {
        Optional<Profile> existingProfileOptional = profileRepository.findByClerkId(profileDTO.getClerkId());

        if (existingProfileOptional.isEmpty()) {
            return null;
        }

        Profile existingProfile = existingProfileOptional.get();
        profileMapper.updateDomain(existingProfile, profileDTO);

        Profile savedProfile = profileRepository.save(existingProfile);
        return profileMapper.toDto(savedProfile);
    }

    public boolean existsByClerkId(String clerkId) {
        return profileRepository.existsByClerkId(clerkId);
    }

    public void deleteProfile(String clerkId) {
        profileRepository.deleteByClerkId(clerkId);
    }
}
