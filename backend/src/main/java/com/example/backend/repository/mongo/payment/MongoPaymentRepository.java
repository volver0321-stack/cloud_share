package com.example.backend.repository.mongo.payment;

import com.example.backend.domain.PaymentDomain;
import com.example.backend.mapper.PaymentMapper;
import com.example.backend.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
@RequiredArgsConstructor
@Profile("!aws")
public class MongoPaymentRepository implements PaymentRepository {

    private final MongoPaymentJpaRepository repository;
    private final PaymentMapper mapper;


    @Override
    public Optional<PaymentDomain> findByOrderId(String orderId) {
        return repository.findByOrderId(orderId).map(mapper::toDomain);
    }

    @Override
    public List<PaymentDomain> findByClerkId(String clerkId) {
        return repository.findByClerkId(clerkId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<PaymentDomain> findByClerkIdOrderByTransactionDateDesc(String clerkId) {
        return repository.findByClerkIdOrderByTransactionDateDesc(clerkId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<PaymentDomain> findByClerkIdAndStatusOrderByTransactionDateDesc(String clerkId, String status) {
        return repository.findByClerkIdAndStatusOrderByTransactionDateDesc(clerkId, status).stream().map(mapper::toDomain).toList();
    }

    @Override
    public PaymentDomain save(PaymentDomain paymentDomain) {
        return mapper.toDomain(repository.save(mapper.toDocument(paymentDomain)));
    }

    @Override
    public void deleteByClerkId(String clerkId) {
        repository.deleteByClerkId(clerkId);
    }
}
