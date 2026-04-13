package com.example.backend.controller;

import com.example.backend.domain.Profile;
import com.example.backend.dto.ProfileDTO;
import com.example.backend.repository.mongo.profile.MongoProfileJpaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class ProfileControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MongoProfileJpaRepository mongoProfileJpaRepository;

    @BeforeEach
    void setUp() {
        mongoProfileJpaRepository.deleteAll();
    }

    @Test
    void registerProfile_persistsProfileInMongo() throws Exception {
        ProfileDTO request = ProfileDTO.builder()
                .clerkId("clerk_123")
                .email("test@example.com")
                .firstName("Taro")
                .lastName("Yamada")
                .photoUrl("https://example.com/avatar.png")
                .build();


         mockMvc.perform(post("/register")
                         .contentType(MediaType.APPLICATION_JSON)
                         .content(objectMapper.writeValueAsString(request)))
                         .andExpect(status().isCreated())
                         .andExpect(jsonPath("$.clerkId").value("clerk_123"))
                         .andExpect(jsonPath("$.email").value("test@example.com"))
                         .andExpect(jsonPath("$.credits").value(5));



        Profile saved = mongoProfileJpaRepository.findByClerkId("clerk_123")
                .map(document -> Profile.builder()
                        .id(document.getId())
                        .clerkId(document.getClerkId())
                        .email(document.getEmail())
                        .firstName(document.getFirstName())
                        .lastName(document.getLastName())
                        .photoUrl(document.getPhotoUrl())
                        .credits(document.getCredits())
                        .createdAt(document.getCreatedAt())
                        .build())
                .orElseThrow();

        assertThat(saved.getClerkId()).isEqualTo("clerk_123");
        assertThat(saved.getEmail()).isEqualTo("test@example.com");
        assertThat(saved.getFirstName()).isEqualTo("Taro");
        assertThat(saved.getLastName()).isEqualTo("Yamada");
        assertThat(saved.getPhotoUrl()).isEqualTo("https://example.com/avatar.png");
        assertThat(saved.getCredits()).isEqualTo(5);
        assertThat(saved.getCreatedAt()).isBeforeOrEqualTo(Instant.now());
    }
}
