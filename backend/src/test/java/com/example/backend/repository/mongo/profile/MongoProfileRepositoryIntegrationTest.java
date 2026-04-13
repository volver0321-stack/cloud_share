package com.example.backend.repository.mongo.profile;

import com.example.backend.domain.Profile;
import com.example.backend.mapper.ProfileMapper;
import com.example.backend.mapper.ProfileMapperImpl;
import com.example.backend.repository.ProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataMongoTest
@Import({MongoProfileRepository.class, ProfileMapperImpl.class})
class MongoProfileRepositoryIntegrationTest {

    @Autowired
    private ProfileRepository profileRepository;
    @Autowired
    private MongoProfileJpaRepository mongoProfileJpaRepository;

    @BeforeEach
    void setUp() {
        mongoProfileJpaRepository.deleteAll();
    }

    @Test
    void saveFindExistsAndDelete_workWithMongo() {
        Profile profile = Profile.builder()
                .clerkId("clerk_123")
                .email("test@example.com")
                .firstName("Taro")
                .lastName("Yamada")
                .photoUrl("https://example.com/avatar.png")
                .credits(5)
                .createdAt(Instant.parse("2026-04-12T00:00:00Z"))
                .build();

        Profile saved = profileRepository.save(profile);

        assertThat(saved.getId()).isNotBlank();
        assertThat(profileRepository.existsByClerkId("clerk_123")).isTrue();

        Optional<Profile> found = profileRepository.findByClerkId("clerk_123");

        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("test@example.com");
        assertThat(found.get().getFirstName()).isEqualTo("Taro");
        assertThat(found.get().getLastName()).isEqualTo("Yamada");
        assertThat(found.get().getCredits()).isEqualTo(5);

        profileRepository.deleteByClerkId("clerk_123");

        assertThat(profileRepository.existsByClerkId("clerk_123")).isFalse();
        assertThat(profileRepository.findByClerkId("clerk_123")).isEmpty();
    }
}
