package com.example.backend.mapper;

import com.example.backend.domain.UserCreditsDomain;
import com.example.backend.dto.UserCreditsDTO;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.Assertions.assertThat;

class UserCreditsDomainMapStructTest {

    private final UserCreditsMapper userCreditsMapper = Mappers.getMapper(UserCreditsMapper.class);

    @Test
    void updateDomain_updatesOnlyProvidedFields() {
        UserCreditsDomain target = UserCreditsDomain.builder()
                .id("credits_1")
                .clerkId("clerk_123")
                .credits(5)
                .plan("BASIC")
                .build();

        UserCreditsDTO source = UserCreditsDTO.builder()
                .credits(10)
                .plan("")
                .build();

        userCreditsMapper.updateDomain(target, source);

        assertThat(target.getCredits()).isEqualTo(10);
        assertThat(target.getPlan()).isEqualTo("BASIC");
        assertThat(target.getClerkId()).isEqualTo("clerk_123");
    }
}
