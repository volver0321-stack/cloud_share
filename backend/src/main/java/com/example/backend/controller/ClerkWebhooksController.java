package com.example.backend.controller;


import com.example.backend.dto.ProfileDTO;
import com.example.backend.mapper.ClerkUserMapper;
import com.example.backend.service.FileMetaDataService;
import com.example.backend.service.PaymentService;
import com.example.backend.service.ProfileService;
import com.example.backend.service.UserCreditsService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.svix.Webhook;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.http.HttpHeaders;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/webhooks")
@RequiredArgsConstructor
@Slf4j
public class ClerkWebhooksController {

    private final ProfileService profileService;
    private final FileMetaDataService fileMetaDataService;
    private final UserCreditsService userCreditsService;
    private final PaymentService paymentService;
    private final ClerkUserMapper clerkUserMapper;
    private final ObjectMapper objectMapper;
    @Value("${clerk.web.hook.secret}")
    private String webhookSecret;

    @PostMapping("/clerk")
    public ResponseEntity<?> handleClerkWebhook(@RequestHeader("svix-id") String svixid,
                                                @RequestHeader("svix-timestamp") String svixTimeStamp,
                                                @RequestHeader("svix-signature") String svixSignature,
                                                @RequestBody String payload) {
        try {
            log.info("Received Clerk webhook: svixId={}", svixid);
            boolean isValid = verifyWebhookSignature(svixid, svixTimeStamp, svixSignature, payload);
            if (!isValid) {
                log.warn("Rejected Clerk webhook because signature verification failed: svixId={}", svixid);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid webhook signature");
            }
            JsonNode rootNode = objectMapper.readTree(payload);
            String eventType = rootNode.path("type").asText();
            log.info("Processing Clerk webhook event: type={}, svixId={}", eventType, svixid);

            switch (eventType) {
                case "user.created":
                case "user.updated":
                    syncUser(rootNode.path("data"));
                    break;
                case "user.deleted":
                    handleUserDeleted(rootNode.path("data"));
                    break;
                default:
                    log.info("Ignoring unsupported Clerk webhook event: type={}, svixId={}", eventType, svixid);
                    break;

            }
            log.info("Completed Clerk webhook event: type={}, svixId={}", eventType, svixid);
            return ResponseEntity.ok().build();

        } catch (Exception e) {
            log.error("Failed to process Clerk webhook: svixId={}", svixid, e);
            throw new RuntimeException(e);
        }

    }

    private void handleUserDeleted(JsonNode data) {
        String clerkId = data.path("id").asText();
        log.info("Deleting account data from Clerk webhook: clerkId={}", clerkId);
        runDeletionStep("files", clerkId, () -> fileMetaDataService.deleteFilesByClerkId(clerkId));
        runDeletionStep("payments", clerkId, () -> paymentService.deletePayments(clerkId));
        runDeletionStep("user credits", clerkId, () -> userCreditsService.deleteUserCredits(clerkId));
        runDeletionStep("profile", clerkId, () -> profileService.deleteProfile(clerkId));
    }

    private void runDeletionStep(String name, String clerkId, Runnable step) {
        try {
            step.run();
        } catch (Exception e) {
            log.error("Failed to delete {} for deleted account: clerkId={}", name, clerkId, e);
        }
    }

    private void syncUser(JsonNode data) {
        ProfileDTO profileDTO = clerkUserMapper.toProfileDto(data);
        if (profileDTO == null) {
            log.warn("Skipping Clerk webhook because payload mapping returned null");
            return;
        }
        log.info("Syncing Clerk user: clerkId={}, email={}", profileDTO.getClerkId(), profileDTO.getEmail());
        profileService.createProfile(profileDTO);
    }


    private boolean verifyWebhookSignature(String svixid, String svixTimeStamp, String svixSignature, String payload) {
        if (isBlank(svixid) || isBlank(svixTimeStamp) || isBlank(svixSignature) || isBlank(payload) || isBlank(webhookSecret)) {
            return false;
        }

        try {
            Webhook webhook = new Webhook(webhookSecret);
            webhook.verify(payload, buildSvixHeaders(svixid, svixTimeStamp, svixSignature));
            return true;
        } catch (Exception e) {
            log.warn("Clerk webhook signature verification failed: svixId={}", svixid, e);
            return false;
        }
    }

    private HttpHeaders buildSvixHeaders(String svixid, String svixTimeStamp, String svixSignature) {
        return HttpHeaders.of(
                Map.of(
                        "svix-id", List.of(svixid),
                        "svix-timestamp", List.of(svixTimeStamp),
                        "svix-signature", List.of(svixSignature)
                ),
                (name, value) -> true
        );
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
