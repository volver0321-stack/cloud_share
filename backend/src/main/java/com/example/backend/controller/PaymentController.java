package com.example.backend.controller;


import com.example.backend.dto.CheckoutSessionRequestDTO;
import com.example.backend.dto.CheckoutSessionResponseDTO;
import com.example.backend.dto.PaymentHistoryDTO;
import com.example.backend.service.PaymentService;
import com.example.backend.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/payments")
public class PaymentController {


    private final PaymentService paymentService;
    private final ProfileService profileService;


    @PostMapping("/checkout-sessions")
    public ResponseEntity<CheckoutSessionResponseDTO> createCheckoutSession(@Valid @RequestBody CheckoutSessionRequestDTO request) {
        return ResponseEntity.ok(paymentService.createCheckoutSession(request));

    }


    @GetMapping("/history")
    public ResponseEntity<List<PaymentHistoryDTO>> getPaymentHistory() {
        return ResponseEntity.ok(paymentService.getPaymentHistory());
    }
}
