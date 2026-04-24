package com.example.backend.repository.mongo.profile;

import com.example.backend.domain.ProfileDomain;
import com.example.backend.mapper.ProfileMapperImpl;
import com.example.backend.repository.ProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Disabled("Requires local MongoDB on localhost:27017")
@DataMongoTest
@Import({MongoProfileRepository.class, ProfileMapperImpl.class})
class MongoProfileDomainRepositoryIntegrationTest {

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
        ProfileDomain profileDomain = ProfileDomain.builder()
                .clerkId("clerk_123")
                .email("test@example.com")
                .firstName("Taro")
                .lastName("Yamada")
                .photoUrl("https://example.com/avatar.png")
                .credits(5)
                .createdAt(Instant.parse("2026-04-12T00:00:00Z"))
                .build();

        ProfileDomain saved = profileRepository.save(profileDomain);

        assertThat(saved.getId()).isNotBlank();
        assertThat(profileRepository.existsByClerkId("clerk_123")).isTrue();

        Optional<ProfileDomain> found = profileRepository.findByClerkId("clerk_123");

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
