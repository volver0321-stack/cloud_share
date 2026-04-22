package com.example.backend.controller;

import com.example.backend.dto.ProfileDTO;
import com.example.backend.mapper.ClerkUserMapper;
import com.example.backend.security.ClerkJwtAuthFilter;
import com.example.backend.service.FileMetaDataService;
import com.example.backend.service.PaymentService;
import com.example.backend.service.ProfileService;
import com.example.backend.service.UserCreditsService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.svix.Webhook;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ClerkWebhooksController.class)
@AutoConfigureMockMvc(addFilters = false)
@TestPropertySource(properties = "clerk.web.hook.secret=whsec_dGVzdC1zZWNyZXQ=")
class ClerkWebhooksControllerTest {

    private static final String WEBHOOK_SECRET =
            "whsec_" + Base64.getEncoder().encodeToString("test-secret".getBytes(StandardCharsets.UTF_8));

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProfileService profileService;

    @MockitoBean
    private ClerkUserMapper clerkUserMapper;

    @MockitoBean
    private ClerkJwtAuthFilter clerkJwtAuthFilter;

    @MockitoBean
    private FileMetaDataService fileMetaDataService;
    @MockitoBean
    private UserCreditsService userCreditsService;
    @MockitoBean
    private PaymentService paymentService;



    @Test
    void handleClerkWebhook_returnsUnauthorized_whenSignatureIsInvalid() throws Exception {
        String payload = """
                {"type":"user.created","data":{"id":"clerk_123"}}
                """;

        mockMvc.perform(post("/webhooks/clerk")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("svix-id", "msg_invalid")
                        .header("svix-timestamp", "1712876400")
                        .header("svix-signature", "v1,invalid-signature")
                        .content(payload))
                .andExpect(status().isUnauthorized());

        then(clerkUserMapper).should(never()).toProfileDto(any(JsonNode.class));
        then(profileService).should(never()).createProfile(any(ProfileDTO.class));
        then(profileService).should(never()).deleteProfile(anyString());
    }

    @Test
    void handleClerkWebhook_createsProfile_whenEventIsUserCreated() throws Exception {
        String payload = """
                {
                  "type": "user.created",
                  "data": {
                    "id": "clerk_123",
                    "email_addresses": [
                      {"email_address": "test@example.com"}
                    ],
                    "first_name": "Taro",
                    "last_name": "Yamada",
                    "image_url": "https://example.com/avatar.png"
                  }
                }
                """;
        ProfileDTO mappedProfile = ProfileDTO.builder()
                .clerkId("clerk_123")
                .email("test@example.com")
                .firstName("Taro")
                .lastName("Yamada")
                .photoUrl("https://example.com/avatar.png")
                .build();
        ProfileDTO savedProfile = ProfileDTO.builder()
                .id("profile_1")
                .clerkId("clerk_123")
                .email("test@example.com")
                .firstName("Taro")
                .lastName("Yamada")
                .credits(5)
                .createdAt(Instant.parse("2026-04-12T00:00:00Z"))
                .build();

        given(clerkUserMapper.toProfileDto(any(JsonNode.class))).willReturn(mappedProfile);
        given(profileService.createProfile(mappedProfile)).willReturn(savedProfile);

        mockMvc.perform(signedWebhookRequest("msg_created", payload))
                .andExpect(status().isOk());

        then(clerkUserMapper).should().toProfileDto(any(JsonNode.class));
        then(profileService).should().createProfile(mappedProfile);
        then(profileService).should(never()).deleteProfile(anyString());
    }

    @Test
    void handleClerkWebhook_deletesProfile_whenEventIsUserDeleted() throws Exception {
        String payload = """
                {
                  "type": "user.deleted",
                  "data": {
                    "id": "clerk_999"
                  }
                }
                """;

        mockMvc.perform(signedWebhookRequest("msg_deleted", payload))
                .andExpect(status().isOk());

        then(profileService).should().deleteProfile("clerk_999");
        then(paymentService).should().deletePayments("clerk_999");
        then(userCreditsService).should().deleteUserCredits("clerk_999");
        then(fileMetaDataService).should().deleteFilesByClerkId("clerk_999");
        then(clerkUserMapper).should(never()).toProfileDto(any(JsonNode.class));
        then(profileService).should(never()).createProfile(any(ProfileDTO.class));
    }

    @Test
    void handleClerkWebhook_ignoresUnsupportedEvent_whenTypeIsUnknown() throws Exception {
        String payload = """
                {
                  "type": "session.created",
                  "data": {
                    "id": "sess_123"
                  }
                }
                """;

        mockMvc.perform(signedWebhookRequest("msg_unknown", payload))
                .andExpect(status().isOk());

        then(clerkUserMapper).should(never()).toProfileDto(any(JsonNode.class));
        then(profileService).should(never()).createProfile(any(ProfileDTO.class));
        then(profileService).should(never()).deleteProfile(anyString());
    }

    @Test
    void handleClerkWebhook_skipsProfileSync_whenMapperReturnsNull() throws Exception {
        String payload = """
                {
                  "type": "user.updated",
                  "data": {
                    "id": "clerk_456"
                  }
                }
                """;

        given(clerkUserMapper.toProfileDto(any(JsonNode.class))).willReturn(null);

        mockMvc.perform(signedWebhookRequest("msg_updated", payload))
                .andExpect(status().isOk());

        then(clerkUserMapper).should().toProfileDto(any(JsonNode.class));
        then(profileService).should(never()).createProfile(any(ProfileDTO.class));
        then(profileService).should(never()).deleteProfile(anyString());
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder signedWebhookRequest(
            String svixId,
            String payload
    ) throws Exception {
        String timestamp = String.valueOf(Instant.now().getEpochSecond());
        String signature = new Webhook(WEBHOOK_SECRET).sign(svixId, Long.parseLong(timestamp), payload);

        return post("/webhooks/clerk")
                .contentType(MediaType.APPLICATION_JSON)
                .header("svix-id", svixId)
                .header("svix-timestamp", timestamp)
                .header("svix-signature", signature)
                .content(payload);
    }
}
