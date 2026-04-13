package com.example.backend.mapper;

import com.example.backend.domain.Profile;
import com.example.backend.dto.ProfileDTO;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.Instant;

import static org.assertj.core.api.Assertions.*;

class UserCreditsMapperTest {

    private final ProfileMapper profileMapper = Mappers.getMapper(ProfileMapper.class);

    @Test
    void updateDomain_updatesOnlyNonBlankFields() {
        Profile target = Profile.builder()
                .id("profile_1")
                .clerkId("clerk_123")
                .email("before@gmail.com")
                .firstName("Taro")
                .lastName("Yamada")
                .photoUrl("http://test.png")
                .credits(5)
                .createdAt(Instant.parse("2026-04-12T00:00:00Z"))
                .build();

        ProfileDTO source =ProfileDTO.builder()
                .email("after@gmail.com")
                .firstName("Hanako")
                .lastName("")
                .photoUrl("")
                .build();

        profileMapper.updateDomain(target,source);

        assertThat(target.getEmail()).isEqualTo("after@gmail.com");
        assertThat(target.getFirstName()).isEqualTo("Hanako");
        assertThat(target.getLastName()).isEqualTo("Yamada");
        assertThat(target.getPhotoUrl()).isEqualTo("http://test.png");
        assertThat(target.getCredits()).isEqualTo(5);
        assertThat(target.getCreatedAt()).isEqualTo(Instant.parse("2026-04-12T00:00:00Z"));
    }
}
