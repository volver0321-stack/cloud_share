package com.example.backend.controller;


import com.example.backend.service.PaymentService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/webhooks/stripe")
public class StripeWebhookController {

    private final PaymentService paymentService;


    @Value("${stripe.webhook-secret}")
    private String webhookSecret;


    @PostMapping
    public ResponseEntity<String> handleStripeWebhook(@RequestBody String payload,
                                                      @RequestHeader("Stripe-Signature") String signHeader) {
        Event event;

        try {
            event = Webhook.constructEvent(payload, signHeader, webhookSecret);
        } catch (SignatureVerificationException e) {
            return ResponseEntity.status(400).body("Invalid signature");
        }

        if ("checkout.session.completed".equals(event.getType())) {
            Session session = (Session) event.getDataObjectDeserializer().getObject().orElseThrow(() -> new RuntimeException("Unable to deserialize checkout session"));

            paymentService.handleCheckoutSessionCompleted(session.getId(),session.getPaymentIntent());
        }

        if ("checkout.session.expired".equals(event.getType())) {
            Session session = (Session) event.getDataObjectDeserializer().getObject().orElseThrow(() -> new RuntimeException("Unable to deserialize checkout session"));

            paymentService.handleCheckoutSessionExpired(session.getId());
        }

        return ResponseEntity.ok("ok");
    }
}
