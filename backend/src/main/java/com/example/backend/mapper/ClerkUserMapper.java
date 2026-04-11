package com.example.backend.mapper;

import com.example.backend.dto.ProfileDTO;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

@Component
public class ClerkUserMapper {

    public ProfileDTO toProfileDto(JsonNode data) {
        if (data == null || data.isMissingNode()) {
            return null;
        }

        return ProfileDTO.builder()
                .clerkId(data.path("id").asText())
                .email(extractPrimaryEmail(data))
                .firstName(data.path("first_name").asText(""))
                .lastName(data.path("last_name").asText(""))
                .photoUrl(data.path("image_url").asText(""))
                .build();
    }

    private String extractPrimaryEmail(JsonNode data) {
        JsonNode emailAddresses = data.path("email_addresses");
        if (!emailAddresses.isArray() || emailAddresses.isEmpty()) {
            return "";
        }

        return emailAddresses.get(0).path("email_address").asText("");
    }
}
