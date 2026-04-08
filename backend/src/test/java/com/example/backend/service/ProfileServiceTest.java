package com.example.backend.service;

import com.example.backend.document.ProfileDocument;
import com.example.backend.dto.ProfileDTO;
import com.example.backend.repository.ProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock
    private ProfileRepository profileRepository;

    @InjectMocks
    private ProfileService profileService;

    @Test
    void createProfileSavesProfileWithDefaultCreditsAndReturnsSavedData() {
        ProfileDTO request = ProfileDTO.builder()
                .clerkId("clerk_123")
                .email("user@example.com")
                .firstName("Jane")
                .lastName("Doe")
                .photoUrl("https://example.com/photo.png")
                .build();

        Instant savedAt = Instant.parse("2026-04-08T00:00:00Z");
        ProfileDocument savedDocument = ProfileDocument.builder()
                .id("profile_1")
                .clerkId("clerk_123")
                .email("user@example.com")
                .firstName("Jane")
                .lastName("Doe")
                .credits(5)
                .photoUrl("https://example.com/photo.png")
                .createdAt(savedAt)
                .build();

        when(profileRepository.save(org.mockito.ArgumentMatchers.any(ProfileDocument.class))).thenReturn(savedDocument);

        ProfileDTO result = profileService.createProfile(request);

        ArgumentCaptor<ProfileDocument> captor = ArgumentCaptor.forClass(ProfileDocument.class);
        verify(profileRepository).save(captor.capture());
        ProfileDocument documentToSave = captor.getValue();

        assertThat(documentToSave.getId()).isNull();
        assertThat(documentToSave.getClerkId()).isEqualTo("clerk_123");
        assertThat(documentToSave.getEmail()).isEqualTo("user@example.com");
        assertThat(documentToSave.getFirstName()).isEqualTo("Jane");
        assertThat(documentToSave.getLastName()).isEqualTo("Doe");
        assertThat(documentToSave.getPhotoUrl()).isEqualTo("https://example.com/photo.png");
        assertThat(documentToSave.getCredits()).isEqualTo(5);
        assertThat(documentToSave.getCreatedAt()).isNotNull();

        assertThat(result.getId()).isEqualTo("profile_1");
        assertThat(result.getClerkId()).isEqualTo("clerk_123");
        assertThat(result.getEmail()).isEqualTo("user@example.com");
        assertThat(result.getFirstName()).isEqualTo("Jane");
        assertThat(result.getLastName()).isEqualTo("Doe");
        assertThat(result.getPhotoUrl()).isEqualTo("https://example.com/photo.png");
        assertThat(result.getCredits()).isEqualTo(5);
        assertThat(result.getCreatedAt()).isEqualTo(savedAt);
    }
}
