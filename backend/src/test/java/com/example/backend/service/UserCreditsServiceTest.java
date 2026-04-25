package com.example.backend.service;

import com.example.backend.domain.UserCreditsDomain;
import com.example.backend.dto.UserCreditsDTO;
import com.example.backend.mapper.UserCreditsMapper;
import com.example.backend.repository.UserCreditsRepository;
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

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class UserCreditsServiceTest {

    @Mock
    private UserCreditsMapper mapper;

    @Mock
    private UserCreditsRepository userCreditsRepository;

    @InjectMocks
    private UserCreditsService userCreditsService;

    @AfterEach
    void tearDown(){
        SecurityContextHolder.clearContext();
    }

    @Test
    void createInitialCredits_savesDefaultCreditsAndReturnsMappedDto() {
        UserCreditsDomain savedCredits = UserCreditsDomain.builder()
                .id("credits_1")
                .clerkId("clerk_123")
                .credits(5)
                .plan("BASIC")
                .build();
        UserCreditsDTO mappedDto = UserCreditsDTO.builder()
                .id("credits_1")
                .clerkId("clerk_123")
                .credits(5)
                .plan("BASIC")
                .build();

        given(userCreditsRepository.save(any(UserCreditsDomain.class))).willReturn(savedCredits);
        given(mapper.toDto(savedCredits)).willReturn(mappedDto);

        UserCreditsDTO result = userCreditsService.createInitialCredits("clerk_123");

        ArgumentCaptor<UserCreditsDomain> savedCaptor = ArgumentCaptor.forClass(UserCreditsDomain.class);
        then(userCreditsRepository).should().save(savedCaptor.capture());
        then(mapper).should().toDto(savedCredits);

        UserCreditsDomain captured = savedCaptor.getValue();
        assertThat(captured.getId()).isNull();
        assertThat(captured.getClerkId()).isEqualTo("clerk_123");
        assertThat(captured.getCredits()).isEqualTo(5);
        assertThat(captured.getPlan()).isEqualTo("BASIC");

        assertThat(result).isSameAs(mappedDto);
    }

    @Test
    void getUserCreditsDomain_returnsExistingCreditsWhenPresent() {
        UserCreditsDomain existingCredits = UserCreditsDomain.builder()
                .id("credits_1")
                .clerkId("clerk_123")
                .credits(7)
                .plan("PRO")
                .build();

        given(userCreditsRepository.findByClerkId("clerk_123")).willReturn(java.util.Optional.of(existingCredits));

        UserCreditsDomain result = userCreditsService.getUserCreditsDomain("clerk_123");

        then(userCreditsRepository).should().findByClerkId("clerk_123");
        then(userCreditsRepository).shouldHaveNoMoreInteractions();
        then(mapper).shouldHaveNoInteractions();
        assertThat(result).isSameAs(existingCredits);
    }

    @Test
    void getUserCreditsDomain_createsInitialCreditsWhenMissing() {
        UserCreditsDomain savedCredits = UserCreditsDomain.builder()
                .id("credits_1")
                .clerkId("clerk_123")
                .credits(5)
                .plan("BASIC")
                .build();

        given(userCreditsRepository.findByClerkId("clerk_123")).willReturn(java.util.Optional.empty());
        given(userCreditsRepository.save(any(UserCreditsDomain.class))).willReturn(savedCredits);

        UserCreditsDomain result = userCreditsService.getUserCreditsDomain("clerk_123");

        ArgumentCaptor<UserCreditsDomain> savedCaptor = ArgumentCaptor.forClass(UserCreditsDomain.class);
        then(userCreditsRepository).should(times(2)).findByClerkId("clerk_123");
        then(userCreditsRepository).should().save(savedCaptor.capture());
        then(mapper).shouldHaveNoInteractions();

        UserCreditsDomain captured = savedCaptor.getValue();
        assertThat(captured.getClerkId()).isEqualTo("clerk_123");
        assertThat(captured.getCredits()).isEqualTo(5);
        assertThat(captured.getPlan()).isEqualTo("BASIC");
        assertThat(result).isSameAs(savedCredits);
    }

    @Test
    void getUserCreditsDomain_returnsExistingCredits_whenCreditsExist() {
        UserCreditsDomain existingCredits = UserCreditsDomain.builder()
                .clerkId("clerk_123")
                .credits(5)
                .plan("BASIC")
                .build();

        given(userCreditsRepository.findByClerkId("clerk_123")).willReturn(Optional.of(existingCredits));

        UserCreditsDomain result = userCreditsService.getUserCreditsDomain("clerk_123");

        assertThat(result).isSameAs(existingCredits);
        then(userCreditsRepository).should().findByClerkId("clerk_123");
    }


    @Test
    void getUserCreditsDomain_createsInitialCredits_whenCreditsDoNotExist() {
        UserCreditsDomain savedCredits = UserCreditsDomain.builder()
                .clerkId("clerk_123")
                .credits(5)
                .plan("BASIC")
                .build();

        given(userCreditsRepository.findByClerkId("clerk_123"))
                .willReturn(Optional.empty());
        given(userCreditsRepository.save(any(UserCreditsDomain.class)))
                .willReturn(savedCredits);

        UserCreditsDomain result = userCreditsService.getUserCreditsDomain("clerk_123");

        ArgumentCaptor<UserCreditsDomain> creditsCaptor = ArgumentCaptor.forClass(UserCreditsDomain.class);
        then(userCreditsRepository).should().save(creditsCaptor.capture());

        UserCreditsDomain captured = creditsCaptor.getValue();
        assertThat(captured.getClerkId()).isEqualTo("clerk_123");
        assertThat(captured.getCredits()).isEqualTo(5);
        assertThat(captured.getPlan()).isEqualTo("BASIC");
        assertThat(result).isSameAs(savedCredits);
    }

    @Test
    void getUserCredit_returnsCurrentUsersCreditsAsDto() {
        setAuthentication("clerk_123");

        UserCreditsDomain domain = UserCreditsDomain.builder()
                .clerkId("clerk_123")
                .credits(5)
                .plan("BASIC")
                .build();
        UserCreditsDTO dto = UserCreditsDTO.builder()
                .clerkId("clerk_123")
                .credits(5)
                .plan("BASIC")
                .build();

        given(userCreditsRepository.findByClerkId("clerk_123"))
                .willReturn(Optional.of(domain));
        given(mapper.toDto(domain)).willReturn(dto);

        UserCreditsDTO result = userCreditsService.getUserCredit();

        assertThat(result).isSameAs(dto);
        then(userCreditsRepository).should().findByClerkId("clerk_123");
        then(mapper).should().toDto(domain);
    }

    @Test
    void hasEnoughCredits_returnsTrue_whenCurrentUserHasEnoughCredits() {
        setAuthentication("clerk_123");

        given(userCreditsRepository.findByClerkId("clerk_123"))
                .willReturn(Optional.of(UserCreditsDomain.builder()
                        .clerkId("clerk_123")
                        .credits(5)
                        .plan("BASIC")
                        .build()));

        Boolean result = userCreditsService.hasEnoughCredits(3);

        assertThat(result).isTrue();
    }

    @Test
    void hasEnoughCredits_returnsFalse_whenCurrentUserDoesNotHaveEnoughCredits() {
        setAuthentication("clerk_123");

        given(userCreditsRepository.findByClerkId("clerk_123"))
                .willReturn(Optional.of(UserCreditsDomain.builder()
                        .clerkId("clerk_123")
                        .credits(2)
                        .plan("BASIC")
                        .build()));

        Boolean result = userCreditsService.hasEnoughCredits(3);

        assertThat(result).isFalse();
    }

    @Test
    void consumeCredits_decrementsCreditsAndSaves_whenCurrentUserHasEnoughCredits() {
        setAuthentication("clerk_123");

        UserCreditsDomain existingCredits = UserCreditsDomain.builder()
                .clerkId("clerk_123")
                .credits(5)
                .plan("BASIC")
                .build();

        UserCreditsDomain savedCredits = UserCreditsDomain.builder()
                .clerkId("clerk_123")
                .credits(3)
                .plan("BASIC")
                .build();

        given(userCreditsRepository.findByClerkId("clerk_123"))
                .willReturn(Optional.of(existingCredits));
        given(userCreditsRepository.save(existingCredits))
                .willReturn(savedCredits);

        UserCreditsDomain result = userCreditsService.consumeCredits(2);

        assertThat(existingCredits.getCredits()).isEqualTo(3);
        assertThat(result).isSameAs(savedCredits);
        then(userCreditsRepository).should().save(existingCredits);
    }

    @Test
    void consumeCredits_returnsNull_whenCurrentUserDoesNotHaveEnoughCredits() {
        setAuthentication("clerk_123");

        UserCreditsDomain existingCredits = UserCreditsDomain.builder()
                .clerkId("clerk_123")
                .credits(1)
                .plan("BASIC")
                .build();

        given(userCreditsRepository.findByClerkId("clerk_123"))
                .willReturn(Optional.of(existingCredits));

        UserCreditsDomain result = userCreditsService.consumeCredits(2);

        assertThat(result).isNull();
        assertThat(existingCredits.getCredits()).isEqualTo(1);
        then(userCreditsRepository).shouldHaveNoMoreInteractions();
    }

    @Test
    void consumeCredits_returnsExistingCredits_whenCreditsToConsumeIsZeroOrLess() {
        setAuthentication("clerk_123");

        UserCreditsDomain existingCredits = UserCreditsDomain.builder()
                .clerkId("clerk_123")
                .credits(5)
                .plan("BASIC")
                .build();

        given(userCreditsRepository.findByClerkId("clerk_123"))
                .willReturn(Optional.of(existingCredits));

        UserCreditsDomain result = userCreditsService.consumeCredits(0);

        assertThat(result).isSameAs(existingCredits);
        assertThat(existingCredits.getCredits()).isEqualTo(5);
        then(userCreditsRepository).should().findByClerkId("clerk_123");
        then(userCreditsRepository).shouldHaveNoMoreInteractions();
    }

    @Test
    void addCredits_incrementsCreditsAndSaves() {
        UserCreditsDomain existingCredits = UserCreditsDomain.builder()
                .clerkId("clerk_123")
                .credits(5)
                .plan("BASIC")
                .build();

        UserCreditsDomain savedCredits = UserCreditsDomain.builder()
                .clerkId("clerk_123")
                .credits(15)
                .plan("BASIC")
                .build();

        given(userCreditsRepository.findByClerkId("clerk_123"))
                .willReturn(Optional.of(existingCredits));
        given(userCreditsRepository.save(existingCredits))
                .willReturn(savedCredits);

        UserCreditsDomain result = userCreditsService.addCredits("clerk_123", 10);

        assertThat(existingCredits.getCredits()).isEqualTo(15);
        assertThat(result).isSameAs(savedCredits);
        then(userCreditsRepository).should().save(existingCredits);
    }

    @Test
    void addCredits_returnsExistingCredits_whenCreditsToAddIsZeroOrLess() {
        UserCreditsDomain existingCredits = UserCreditsDomain.builder()
                .clerkId("clerk_123")
                .credits(5)
                .plan("BASIC")
                .build();

        given(userCreditsRepository.findByClerkId("clerk_123"))
                .willReturn(Optional.of(existingCredits));

        UserCreditsDomain result = userCreditsService.addCredits("clerk_123", 0);

        assertThat(result).isSameAs(existingCredits);
        assertThat(existingCredits.getCredits()).isEqualTo(5);
        then(userCreditsRepository).should().findByClerkId("clerk_123");
        then(userCreditsRepository).shouldHaveNoMoreInteractions();
    }

    @Test
    void deleteUserCredits_delegatesToRepository() {
        userCreditsService.deleteUserCredits("clerk_123");

        then(userCreditsRepository).should().deleteByClerkId("clerk_123");
    }

    @Test
    void getUserCreditsDomain_throws_whenCurrentUserIsNotAuthenticated() {
        assertThatThrownBy(() -> userCreditsService.getUserCreditsDomain())
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining("User not authenticated");
    }



    private void setAuthentication(String clerkId) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(clerkId, null)
        );
    }
}