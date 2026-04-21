package com.example.backend.repository;

import com.example.backend.domain.PaymentDomain;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository {


    Optional<PaymentDomain> findByOrderId(String orderId);

    List<PaymentDomain> findByClerkId(String clerkId);

    List<PaymentDomain> findByClerkIdOrderByTransactionDateDesc(String clerkId);

    List<PaymentDomain> findByClerkIdAndStatusOrderByTransactionDateDesc(String clerkId, String status);

    PaymentDomain save(PaymentDomain paymentDomain);

    void deleteByClerkId(String clerkId);
}
