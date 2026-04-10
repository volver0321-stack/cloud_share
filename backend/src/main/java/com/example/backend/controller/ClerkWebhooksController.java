package com.example.backend.controller;


import com.example.backend.dto.ProfileDTO;
import com.example.backend.service.ProfileService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/webhooks")
@RequiredArgsConstructor
public class ClerkWebhooksController {

    @Value("${clerk.web.hook.secret}")
    private String webhookSecret;

    private final ProfileService profileService;


    @PostMapping("/clerk")

    public ResponseEntity<?> handleClerkWebhook(@RequestHeader("svix-id") String svixid,
                                                @RequestHeader("svx-timestamp") String svixTimeStamp,
                                                @RequestHeader("svix-signature") String svixSignature,
                                                @RequestBody String payload) {
        try {
            boolean isValid = verifyWebhookSignature(svixid, svixTimeStamp, svixSignature, payload);
            if (!isValid) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid webhook signature");
            }
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(payload);
            String eventType = rootNode.path("type").asText();

            switch (eventType) {
                case "user.created":
                    handleUserCreated(rootNode.path("data"));
                    break;
                case "user.updated":
                    handleUserUpdated(rootNode.path("data"));
                    break;
                case "user.deleted":
                    handleUserDeleted(rootNode.path("data"));
                    break;

            }
            return ResponseEntity.ok().build();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    private void handleUserDeleted(JsonNode data) {
        String clerkId = data.path("id").asText();
        profileService.deleteProfile(clerkId);
    }

    private void handleUserUpdated(JsonNode data) {
        String clerkId = data.path("id").asText();
        String email = "";
        JsonNode emailAddresses = data.path("email_addresses");
        if (emailAddresses.isArray() && !emailAddresses.isEmpty()) {
            email = emailAddresses.get(0).path("email_addresses").asText();
        }
        String firstname = data.path("first_name").asText("");
        String lastname = data.path("last_name").asText("");
        String photoUrl = data.path("image_url").asText("");

        ProfileDTO updateProfile = ProfileDTO.builder()
                .clerkId(clerkId)
                .email(email)
                .firstName(firstname)
                .lastName(lastname)
                .photoUrl(photoUrl)
                .build();

        updateProfile = profileService.updateProfile(updateProfile);
        if (updateProfile == null) {
            handleUserCreated(data);
        }

    }

    private void handleUserCreated(JsonNode data) {
        String clerkId = data.path("id").asText();

        String email = "";
        JsonNode emailAddresses = data.path("email_addresses");
        if (emailAddresses.isArray() && !emailAddresses.isEmpty()) {
            email = emailAddresses.get(0).path("email_addresses").asText();
        }
        String firstname = data.path("first_name").asText("");
        String lastname = data.path("last_name").asText("");
        String photoUrl = data.path("image_url").asText("");

        ProfileDTO newProfile = ProfileDTO.builder()
                .clerkId(clerkId)
                .email(email)
                .firstName(firstname)
                .lastName(lastname)
                .photoUrl(photoUrl)
                .build();

        profileService.createProfile(newProfile);
    }



    private boolean verifyWebhookSignature(String svixid, String svixTimeStamp, String svixSignature, String payload) {
        //validate the signature
        return true;
    }
}
