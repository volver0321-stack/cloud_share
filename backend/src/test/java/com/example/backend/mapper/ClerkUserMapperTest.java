package com.example.backend.mapper;

import com.example.backend.dto.ProfileDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;


import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;


class ClerkUserMapperTest {
    private final ClerkUserMapper clerkUserMapper = new ClerkUserMapper();
    private final ObjectMapper objectMapper = new ObjectMapper();


    @Test
    void toProfileDto_mapsClerkWebhookPayload() throws Exception {
        JsonNode data = objectMapper.readTree("""
                {
                "id":"clerk_123",
                "first_name":"Taro",
                "last_name":"Yamada",
                "image_url":"https://test.com",
                "email_addresses":[
                    {"email_address":"test@test.com"}
                  ]
                }
                """);

        ProfileDTO result = clerkUserMapper.toProfileDto(data);

        assertThat(result.getClerkId()).isEqualTo("clerk_123");
        assertThat(result.getFirstName()).isEqualTo("Taro");
        assertThat(result.getLastName()).isEqualTo("Yamada");
        assertThat(result.getPhotoUrl()).isEqualTo("https://test.com");
        assertThat(result.getEmail()).isEqualTo("test@test.com");

    }
}