package com.example.backend.service;


import com.example.backend.domain.CreditPack;
import com.example.backend.domain.PaymentDomain;
import com.example.backend.domain.ProfileDomain;
import com.example.backend.dto.CheckoutSessionRequestDTO;
import com.example.backend.dto.CheckoutSessionResponseDTO;
import com.example.backend.dto.PaymentHistoryDTO;
import com.example.backend.mapper.PaymentMapper;
import com.example.backend.repository.PaymentRepository;
import com.stripe.Stripe;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final ProfileService profileService;
    private final UserCreditsService userCreditsService;
    private final PaymentMapper paymentMapper;
    private final PaymentRepository paymentRepository;
    // private final PaymentDocument paymentDocument;


    @Value("${stripe.secret-key}")
    private String stripeSecretKey;
    @Value("${stripe.checkout.success-url}")
    private String successUrl;
    @Value("${stripe.checkout.cancel-url}")
    private String cancelUrl;


    public CheckoutSessionResponseDTO createCheckoutSession(CheckoutSessionRequestDTO request) {
        try {
            ProfileDomain currentProfileDomain = profileService.getCurrentProfileDomain();
            String clerkId = currentProfileDomain.getClerkId();

            CreditPack pack = CreditPack.fromPlanId(request.getPlanId());

            Stripe.apiKey = stripeSecretKey;

            SessionCreateParams params =
                    SessionCreateParams.builder()
                            .setMode(SessionCreateParams.Mode.PAYMENT)
                            .setSuccessUrl(successUrl)
                            .setCancelUrl(cancelUrl)
                            .setExpiresAt(Instant.now().plus(Duration.ofMinutes(30)).getEpochSecond())
                            .addLineItem(
                                    SessionCreateParams.LineItem.builder()
                                            .setQuantity(1L)
                                            // Provide the exact Price ID (for example, price_1234) of the product you want to sell
                                            .setPrice(pack.getPriceId())
                                            .build())
                            .putMetadata("clerkId", clerkId)
                            .putMetadata("planId", pack.getPlanId())
                            .putMetadata("credits", String.valueOf(pack.getCredits()))
                            .build();

            Session session = Session.create(params);

            PaymentDomain paymentDomain = PaymentDomain.builder()
                    .clerkId(clerkId)
                    .orderId(session.getId())
                    .paymentId(session.getPaymentIntent())
                    .planId(pack.getPlanId())
                    .amount(pack.getAmount())
                    .currency(pack.getCurrency())
                    .creditsAdded(pack.getCredits())
                    .status("PENDING")
                    .transactionDate(LocalDateTime.now())
                    .build();
            paymentRepository.save(paymentDomain);

            return CheckoutSessionResponseDTO.builder().
                    sessionId(session.getId())
                    .url(session.getUrl())
                    .build();

        } catch (Exception e) {
            throw new RuntimeException("Failed to create checkout session", e);
        }
    }


    public void handleCheckoutSessionCompleted(String sessionId, String paymentIntentId) {
        PaymentDomain paymentDomain = paymentRepository.findByOrderId(sessionId).orElseThrow(() -> new RuntimeException("payment not found for session" + sessionId));

        if ("SUCCEEDED".equals(paymentDomain.getStatus())) {
            return;
        }

        if (!"PENDING".equals(paymentDomain.getStatus())) {
            throw new RuntimeException("payment is not Pending:" + sessionId);
        }

        userCreditsService.addCredits(
                paymentDomain.getClerkId(),
                paymentDomain.getCreditsAdded()
        );

        paymentDomain.setPaymentId(paymentIntentId);
        paymentDomain.setStatus("SUCCEEDED");
        paymentDomain.setTransactionDate(LocalDateTime.now());

        paymentRepository.save(paymentDomain);
    }

    public void handleCheckoutSessionExpired(String sessionId) {
        PaymentDomain paymentDomain = paymentRepository.findByOrderId(sessionId).orElseThrow(() -> new RuntimeException("payment not found for session" + sessionId));

        if (!"PENDING".equals(paymentDomain.getStatus())) {
            return;
        }

        paymentDomain.setStatus("EXPIRED");
        paymentDomain.setTransactionDate(LocalDateTime.now());

        paymentRepository.save(paymentDomain);
    }

    public List<PaymentHistoryDTO> getPaymentHistory() {
        ProfileDomain currentProfileDomain = profileService.getCurrentProfileDomain();

        return paymentMapper.toHistoryDto(paymentRepository.findByClerkIdAndStatusOrderByTransactionDateDesc(currentProfileDomain.getClerkId(), "SUCCEEDED"));
        
    }

    public void deletePayments(String clerkId) {
        log.info("Deleting payments: clerkId={}", clerkId);
        paymentRepository.deleteByClerkId(clerkId);
    }
}
