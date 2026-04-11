package com.example.backend.mapper;

import com.example.backend.domain.Profile;
import com.example.backend.document.ProfileDocument;
import com.example.backend.dto.ProfileDTO;
import org.springframework.stereotype.Component;

@Component
public class ProfileMapper {

    public Profile toDomain(ProfileDocument document) {
        if (document == null) {
            return null;
        }

        return Profile.builder()
                .id(document.getId())
                .clerkId(document.getClerkId())
                .email(document.getEmail())
                .firstName(document.getFirstName())
                .lastName(document.getLastName())
                .credits(document.getCredits())
                .photoUrl(document.getPhotoUrl())
                .createdAt(document.getCreatedAt())
                .build();
    }

    public ProfileDocument toDocument(Profile profile) {
        if (profile == null) {
            return null;
        }

        return ProfileDocument.builder()
                .id(profile.getId())
                .clerkId(profile.getClerkId())
                .email(profile.getEmail())
                .firstName(profile.getFirstName())
                .lastName(profile.getLastName())
                .credits(profile.getCredits())
                .photoUrl(profile.getPhotoUrl())
                .createdAt(profile.getCreatedAt())
                .build();
    }

    public ProfileDTO toDto(Profile profile) {
        if (profile == null) {
            return null;
        }

        return ProfileDTO.builder()
                .id(profile.getId())
                .clerkId(profile.getClerkId())
                .email(profile.getEmail())
                .firstName(profile.getFirstName())
                .lastName(profile.getLastName())
                .photoUrl(profile.getPhotoUrl())
                .credits(profile.getCredits())
                .createdAt(profile.getCreatedAt())
                .build();
    }

    public Profile toNewDomain(ProfileDTO dto) {
        if (dto == null) {
            return null;
        }

        return Profile.builder()
                .id(dto.getId())
                .clerkId(dto.getClerkId())
                .email(dto.getEmail())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .credits(dto.getCredits())
                .photoUrl(dto.getPhotoUrl())
                .createdAt(dto.getCreatedAt())
                .build();
    }

    public void updateDomain(Profile target, ProfileDTO source) {
        if (target == null || source == null) {
            return;
        }

        if (hasText(source.getEmail())) {
            target.setEmail(source.getEmail());
        }
        if (hasText(source.getFirstName())) {
            target.setFirstName(source.getFirstName());
        }
        if (hasText(source.getLastName())) {
            target.setLastName(source.getLastName());
        }
        if (hasText(source.getPhotoUrl())) {
            target.setPhotoUrl(source.getPhotoUrl());
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

}
