package com.example.backend.service;

import com.example.backend.domain.ProfileDomain;
import com.example.backend.dto.ProfileDTO;
import com.example.backend.mapper.ProfileMapper;
import com.example.backend.repository.ProfileRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock
    private ProfileRepository profileRepository;

    @Mock
    private ProfileMapper profileMapper;

    @Mock
    private UserCreditsService userCreditsService;

    @InjectMocks
    private ProfileService profileService;

    @Test
    void createProfile_createsProfileWithDefaultCreditsAndInitialUserCredits() {
        ProfileDTO request = ProfileDTO.builder()
                .clerkId("clerk_123")
                .email("test@example.com")
                .firstName("Taro")
                .lastName("Yamada")
                .photoUrl("https://example.com/avatar.png")
                .build();
        ProfileDomain newProfileDomain = ProfileDomain.builder()
                .clerkId("clerk_123")
                .email("test@example.com")
                .firstName("Taro")
                .lastName("Yamada")
                .photoUrl("https://example.com/avatar.png")
                .build();
        ProfileDomain savedProfileDomain = ProfileDomain.builder()
                .id("profile_1")
                .clerkId("clerk_123")
                .email("test@example.com")
                .firstName("Taro")
                .lastName("Yamada")
                .photoUrl("https://example.com/avatar.png")
                .credits(5)
                .createdAt(Instant.parse("2026-04-12T00:00:00Z"))
                .build();

        ProfileDTO response = ProfileDTO.builder()
                .id("profile_1")
                .clerkId("clerk_123")
                .email("test@example.com")
                .firstName("Taro")
                .lastName("Yamada")
                .photoUrl("https://example.com/avatar.png")
                .credits(5)
                .createdAt(Instant.parse("2026-04-12T00:00:00Z"))
                .build();

        given(profileRepository.existsByClerkId("clerk_123")).willReturn(false);
        given(profileMapper.toNewDomain(request)).willReturn(newProfileDomain);
        given(profileRepository.save(any(ProfileDomain.class))).willReturn(savedProfileDomain);
        given(profileMapper.toDto(savedProfileDomain)).willReturn(response);

        ProfileDTO result = profileService.createProfile(request);

        ArgumentCaptor<ProfileDomain> profileCaptor = ArgumentCaptor.forClass(ProfileDomain.class);
        then(profileRepository).should().existsByClerkId("clerk_123");
        then(profileMapper).should().toNewDomain(request);
        then(profileRepository).should().save(profileCaptor.capture());
        then(userCreditsService).should().createInitialCredits("clerk_123");
        then(profileMapper).should().toDto(savedProfileDomain);

        ProfileDomain captured = profileCaptor.getValue();
        assertThat(captured.getClerkId()).isEqualTo("clerk_123");
        assertThat(captured.getCredits()).isEqualTo(5);
        assertThat(captured.getCreatedAt()).isNotNull();
        assertThat(result).isSameAs(response);
    }

//    createProfile_updatesExistingProfile_whenClerkIdAlreadyExists


    @Test
    void createProfile_updateExistingProfile_whenClerkIdAlreadyExists() {
        ProfileDTO request = ProfileDTO.builder()
                .clerkId("clerk_123")
                .email("update@example.com")
                .firstName("Hanako")
                .build();

        ProfileDomain existProfileDomain = ProfileDomain.builder()
                .id("profile_1")
                .clerkId("clerk_123")
                .email("before@example.com")
                .firstName("Taro")
                .lastName("Yamada")
                .credits(5)
                .createdAt(Instant.parse("2026-04-12T00:00:00Z"))
                .build();

        ProfileDomain saveProfileDomain = ProfileDomain.builder()
                .id("profile_1")
                .clerkId("clerk_123")
                .email("update@example.com")
                .firstName("Hanako")
                .lastName("Yamada")
                .credits(5)
                .createdAt(Instant.parse("2026-04-12T00:00:00Z"))
                .build();


        ProfileDTO response = ProfileDTO.builder()
                .id("profile_1")
                .clerkId("clerk_123")
                .email("update@example.com")
                .firstName("Hanako")
                .lastName("Yamada")
                .photoUrl("https://example.com/avatar.png")
                .credits(5)
                .createdAt(Instant.parse("2026-04-12T00:00:00Z"))
                .build();

        given(profileRepository.existsByClerkId("clerk_123")).willReturn(true);
        given(profileRepository.findByClerkId("clerk_123")).willReturn(Optional.of(existProfileDomain));
        given(profileRepository.save(existProfileDomain)).willReturn(saveProfileDomain);
        given(profileMapper.toDto(saveProfileDomain)).willReturn(response);

        ProfileDTO result = profileService.createProfile(request);

        then(profileRepository).should().existsByClerkId("clerk_123");
        then(profileRepository).should().findByClerkId("clerk_123");
        then(profileMapper).should().updateDomain(existProfileDomain, request);
        then(profileRepository).should().save(existProfileDomain);
        then(userCreditsService).should(never()).createInitialCredits(any());
        then(profileMapper).should().toDto(saveProfileDomain);
        assertThat(result).isSameAs(response);


    }

    @Test
    void updateProfile_returnsNull_whenProfileDoesNotExist() {
        ProfileDTO request = ProfileDTO.builder()
                .clerkId("clerk_missing")
                .email("missing@example.com")
                .build();

        given(profileRepository.findByClerkId("clerk_missing")).willReturn(Optional.empty());

        ProfileDTO result = profileService.updateProfile(request);

        then(profileRepository).should().findByClerkId("clerk_missing");
        then(profileMapper).should(never()).updateDomain(any(), any());
        then(profileRepository).should(never()).save(any());
        then(profileMapper).should(never()).toDto(any());
        assertThat(result).isNull();
    }

    @Test
    void existsByClerkId_delegatesToRepository() {
        given(profileRepository.existsByClerkId("clerk_123")).willReturn(true);

        boolean result = profileService.existsByClerkId("clerk_123");

        then(profileRepository).should().existsByClerkId("clerk_123");
        assertThat(result).isTrue();
    }

    @Test
    void deleteProfile_delegatesToRepository() {
        profileService.deleteProfile("clerk_123");

        then(profileRepository).should().deleteByClerkId("clerk_123");
    }


    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getCurrentProfileDomain_returnCurrentUserProfile_whenAuthenticatedProfileExists() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("clerk_123", null));


        ProfileDomain profile = ProfileDomain.builder()
                .id("profile_1")
                .clerkId("clerk_123")
                .email("test@email.com")
                .firstName("Taro")
                .lastName("Yamada")
                .credits(5)
                .build();


        given(profileRepository.findByClerkId("clerk_123")).willReturn(Optional.of(profile));

        ProfileDomain result = profileService.getCurrentProfileDomain();

        assertThat(result).isSameAs(profile);
        then(profileRepository).should().findByClerkId("clerk_123");
    }

    @Test
    void getCurrentProfileDomain_throws_whenUserIsNotAuthenticated() {
        SecurityContextHolder.clearContext();

        assertThatThrownBy(() -> profileService.getCurrentProfile()).isInstanceOf(UsernameNotFoundException.class).hasMessage("User not authenticated");

        then(profileRepository).should(never()).findByClerkId(any());
    }

    @Test
    void getCurrentProfileDomain_throws_whenProfileDoesNotExist() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("clerk_missing", null)
        );

        given(profileRepository.findByClerkId("clerk_missing")).willReturn(Optional.empty());

        assertThatThrownBy(() -> profileService.getCurrentProfileDomain()).isInstanceOf(UsernameNotFoundException.class).hasMessage("Profile not found: clerk_missing");

        then(profileRepository).should().findByClerkId("clerk_missing");


    }



}
