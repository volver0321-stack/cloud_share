package com.example.backend.repository.mongo.payment;

import com.example.backend.repository.mongo.document.PaymentDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface MongoPaymentJpaRepository extends MongoRepository<PaymentDocument, String> {

    Optional<PaymentDocument> findByOrderId(String orderId);

    List<PaymentDocument> findByClerkId(String clerkId);

    List<PaymentDocument> findByClerkIdOrderByTransactionDateDesc(String clerkId);

    List<PaymentDocument> findByClerkIdAndStatusOrderByTransactionDateDesc(String clerkId, String status);

    void deleteByClerkId(String clerkId);

}
