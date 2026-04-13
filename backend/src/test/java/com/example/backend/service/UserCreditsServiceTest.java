package com.example.backend.service;

import com.example.backend.domain.UserCredits;
import com.example.backend.dto.UserCreditsDTO;
import com.example.backend.mapper.UserCreditsMapper;
import com.example.backend.repository.UserCreditsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class UserCreditsServiceTest {

    @Mock
    private UserCreditsMapper mapper;

    @Mock
    private UserCreditsRepository repo;

    @InjectMocks
    private UserCreditsService userCreditsService;

    @Test
    void createInitialCredits_savesDefaultCreditsAndReturnsMappedDto() {
        UserCredits savedCredits = UserCredits.builder()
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

        given(repo.save(any(UserCredits.class))).willReturn(savedCredits);
        given(mapper.toDto(savedCredits)).willReturn(mappedDto);

        UserCreditsDTO result = userCreditsService.createInitialCredits("clerk_123");

        ArgumentCaptor<UserCredits> savedCaptor = ArgumentCaptor.forClass(UserCredits.class);
        then(repo).should().save(savedCaptor.capture());
        then(mapper).should().toDto(savedCredits);

        UserCredits captured = savedCaptor.getValue();
        assertThat(captured.getId()).isNull();
        assertThat(captured.getClerkId()).isEqualTo("clerk_123");
        assertThat(captured.getCredits()).isEqualTo(5);
        assertThat(captured.getPlan()).isEqualTo("BASIC");

        assertThat(result).isSameAs(mappedDto);
    }

    @Test
    void getUserCreditsDomain_returnsExistingCreditsWhenPresent() {
        UserCredits existingCredits = UserCredits.builder()
                .id("credits_1")
                .clerkId("clerk_123")
                .credits(7)
                .plan("PRO")
                .build();

        given(repo.findByClerkId("clerk_123")).willReturn(java.util.Optional.of(existingCredits));

        UserCredits result = userCreditsService.getUserCreditsDomain("clerk_123");

        then(repo).should().findByClerkId("clerk_123");
        then(repo).shouldHaveNoMoreInteractions();
        then(mapper).shouldHaveNoInteractions();
        assertThat(result).isSameAs(existingCredits);
    }

    @Test
    void getUserCreditsDomain_createsInitialCreditsWhenMissing() {
        UserCredits savedCredits = UserCredits.builder()
                .id("credits_1")
                .clerkId("clerk_123")
                .credits(5)
                .plan("BASIC")
                .build();

        given(repo.findByClerkId("clerk_123")).willReturn(java.util.Optional.empty());
        given(repo.save(any(UserCredits.class))).willReturn(savedCredits);

        UserCredits result = userCreditsService.getUserCreditsDomain("clerk_123");

        ArgumentCaptor<UserCredits> savedCaptor = ArgumentCaptor.forClass(UserCredits.class);
        then(repo).should().findByClerkId("clerk_123");
        then(repo).should().save(savedCaptor.capture());
        then(mapper).shouldHaveNoInteractions();

        UserCredits captured = savedCaptor.getValue();
        assertThat(captured.getClerkId()).isEqualTo("clerk_123");
        assertThat(captured.getCredits()).isEqualTo(5);
        assertThat(captured.getPlan()).isEqualTo("BASIC");
        assertThat(result).isSameAs(savedCredits);
    }
}
