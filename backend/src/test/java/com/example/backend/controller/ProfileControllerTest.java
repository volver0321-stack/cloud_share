package com.example.backend.controller;

import com.example.backend.dto.ProfileDTO;
import com.example.backend.security.ClerkJwtAuthFilter;
import com.example.backend.service.ProfileService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProfileController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProfileService profileService;

    @MockitoBean
    private ClerkJwtAuthFilter clerkJwtAuthFilter;

    @Test
    void registerProfile_returnsCreated_whenProfileDoesNotExist() throws Exception {
        ProfileDTO request = ProfileDTO.builder()
                .clerkId("clerk_123")
                .email("test@example.com")
                .firstName("Taro")
                .lastName("Yamada")
                .build();

        ProfileDTO response = ProfileDTO.builder()
                .id("profile_1")
                .clerkId("clerk_123")
                .email("test@example.com")
                .firstName("Taro")
                .lastName("Yamada")
                .credits(5)
                .createdAt(Instant.parse("2026-04-12T00:00:00Z"))
                .build();

        given(profileService.existsByClerkId("clerk_123")).willReturn(false);
        given(profileService.createProfile(any(ProfileDTO.class))).willReturn(response);

        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("profile_1"))
                .andExpect(jsonPath("$.clerkId").value("clerk_123"))
                .andExpect(jsonPath("$.email").value("test@example.com"));

        then(profileService).should().existsByClerkId("clerk_123");
        then(profileService).should().createProfile(any(ProfileDTO.class));
    }

    @Test
    void registerProfile_returnsOk_whenProfileAlreadyExists() throws Exception {
        ProfileDTO request = ProfileDTO.builder()
                .clerkId("clerk_123")
                .email("test@example.com")
                .firstName("Taro")
                .lastName("Yamada")
                .build();

        given(profileService.existsByClerkId("clerk_123")).willReturn(true);
        given(profileService.createProfile(any(ProfileDTO.class))).willReturn(request);

        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clerkId").value("clerk_123"));

        then(profileService).should().existsByClerkId("clerk_123");
        then(profileService).should().createProfile(any(ProfileDTO.class));
    }

    @Test
    void registerProfile_returnsBadRequest_whenRequestIsInvalid() throws Exception {
        ProfileDTO invalidRequest = ProfileDTO.builder()
                .clerkId("")
                .email("not-an-email")
                .firstName("")
                .lastName("")
                .build();

        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        then(profileService).should(never()).existsByClerkId(any());
        then(profileService).should(never()).createProfile(any(ProfileDTO.class));
    }

    @Test
    void registerProfile_returnConflict_whenDuplicateEmailOccurs() throws Exception {
        ProfileDTO request = ProfileDTO.builder()
                .clerkId("clerk_123")
                .email("test@gmail.com")
                .firstName("Taro")
                .lastName("Yammada")
                .build();

        given(profileService.existsByClerkId("clerk_123")).willReturn(false);
        given(profileService.createProfile(any(ProfileDTO.class))).willThrow(new DuplicateKeyException("duplicate email"));

        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Email already exists"));

        then(profileService).should().existsByClerkId("clerk_123");
        then(profileService).should().createProfile(any(ProfileDTO.class));

    }

}
