package com.example.backend.controller;

import com.example.backend.dto.ProfileDTO;
import com.example.backend.service.ProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProfileController.class)
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProfileService profileService;

    @Test
    void registerProfileReturnsCreatedProfile() throws Exception {
        ProfileDTO response = ProfileDTO.builder()
                .id("profile_1")
                .clerkId("clerk_123")
                .email("user@example.com")
                .firstName("Jane")
                .lastName("Doe")
                .credits(5)
                .photoUrl("https://example.com/photo.png")
                .createdAt(Instant.parse("2026-04-08T00:00:00Z"))
                .build();

        when(profileService.createProfile(any(ProfileDTO.class))).thenReturn(response);

        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clerkId": "clerk_123",
                                  "email": "user@example.com",
                                  "firstName": "Jane",
                                  "lastName": "Doe",
                                  "photoUrl": "https://example.com/photo.png"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("profile_1"))
                .andExpect(jsonPath("$.email").value("user@example.com"))
                .andExpect(jsonPath("$.credits").value(5));

        verify(profileService).createProfile(any(ProfileDTO.class));
    }

    @Test
    void registerProfileReturnsBadRequestWhenRequiredFieldsAreMissing() throws Exception {
        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "not-an-email",
                                  "firstName": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.clerkId").value("clerkId is required"))
                .andExpect(jsonPath("$.errors.email").value("email must be a valid email address"))
                .andExpect(jsonPath("$.errors.firstName").value("firstName is required"))
                .andExpect(jsonPath("$.errors.lastName").value("lastName is required"));
    }
}
