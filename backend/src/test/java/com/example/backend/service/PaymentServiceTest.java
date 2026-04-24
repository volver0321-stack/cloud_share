package com.example.backend.service;

import com.example.backend.domain.PaymentDomain;
import com.example.backend.mapper.PaymentMapper;
import com.example.backend.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;



@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private ProfileService profileService;
    @Mock
    private UserCreditsService userCreditsService;
    @Mock
    private PaymentMapper paymentMapper;
    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentService paymentService;


    @Test
    void handleCheckoutSessionCompleted_addCreditsAndMarksPaymentSucceeded_whenPaymentIsPending() {

        PaymentDomain payment = PaymentDomain.builder()
                .clerkId("clerk_123")
                .orderId("test_123")
                .paymentId(null)
                .planId("premium")
                .amount(500)
                .currency("jpy")
                .creditsAdded(100)
                .status("PENDING")
                .transactionDate(LocalDateTime.parse("2007-12-03T10:15:30"))
                .build();

        given(paymentRepository.findByOrderId("test_123")).willReturn(Optional.of(payment));

        paymentService.handleCheckoutSessionCompleted("test_123","pi_test");

        ArgumentCaptor<PaymentDomain> paymentCaptor = ArgumentCaptor.forClass(PaymentDomain.class);
        then(userCreditsService).should().addCredits("clerk_123", 100);
        then(paymentRepository).should().save(paymentCaptor.capture());

        PaymentDomain savedPayment = paymentCaptor.getValue();
        assertThat(savedPayment).isSameAs(payment);
        assertThat(savedPayment.getPaymentId()).isEqualTo("pi_test");
        assertThat(savedPayment.getStatus()).isEqualTo("SUCCEEDED");
        assertThat(savedPayment.getTransactionDate()).isNotNull();
    }

    @Test
    void handleCheckoutSessionCompleted_doesNothing_whenPaymentAlreadySucceeded() {
        PaymentDomain payment = PaymentDomain.builder()
                .clerkId("clerk_123")
                .orderId("cs_test_123")
                .status("SUCCEEDED")
                .creditsAdded(100)
                .build();

        given(paymentRepository.findByOrderId("cs_test_123"))
                .willReturn(Optional.of(payment));

        paymentService.handleCheckoutSessionCompleted("cs_test_123", "pi_test_123");

        then(userCreditsService).should(never()).addCredits(anyString(), anyInt());
        then(paymentRepository).should(never()).save(any(PaymentDomain.class));
    }

    @Test
    void handleCheckoutSessionExpired() {
    }

    @Test
    void getPaymentHistory() {
    }

    @Test
    void deletePayments() {
    }
}