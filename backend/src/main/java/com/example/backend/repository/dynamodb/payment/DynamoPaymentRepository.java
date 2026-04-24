package com.example.backend.repository.dynamodb.payment;

import com.example.backend.domain.PaymentDomain;
import com.example.backend.mapper.PaymentMapper;
import com.example.backend.repository.PaymentRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.*;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Profile("aws")
@RequiredArgsConstructor
public class DynamoPaymentRepository implements PaymentRepository {
    private static final String ORDER_ID_INDEX = "orderId-index";
    private static final String CLERK_ID_TRANSACTION_DATE_INDEX = "clerkId-transactionDate-index";
    private static final String CLERK_ID_STATUS_TRANSACTION_DATE_INDEX = "clerkIdStatus-transactionDate-index";

    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;
    private final PaymentMapper mapper;

    @Value("${dynamodb.table-prefix}")
    private String tablePrefix;

    private DynamoDbTable<PaymentItem> table;
    private DynamoDbIndex<PaymentItem> orderIdIndex;
    private DynamoDbIndex<PaymentItem> clerkIdTransactionDateIndex;
    private DynamoDbIndex<PaymentItem> clerkIdStatusTransactionDateIndex;


    @PostConstruct
    void init() {
        this.table = dynamoDbEnhancedClient.table(
                tablePrefix + "-payments",
                TableSchema.fromBean(PaymentItem.class)
        );
        this.orderIdIndex = table.index(ORDER_ID_INDEX);
        this.clerkIdTransactionDateIndex = table.index(CLERK_ID_TRANSACTION_DATE_INDEX);
        this.clerkIdStatusTransactionDateIndex = table.index(CLERK_ID_STATUS_TRANSACTION_DATE_INDEX);
    }


    @Override
    public Optional<PaymentDomain> findByOrderId(String orderId) {
        return orderIdIndex.query(QueryConditional.keyEqualTo(
                        Key.builder()
                                .partitionValue(orderId)
                                .build()
                ))
                .stream()
                .flatMap(page -> page.items().stream())
                .findFirst()
                .map(mapper::toDomain);
    }

    @Override
    public List<PaymentDomain> findByClerkId(String clerkId) {
        return queryByClerkId(clerkId);
    }

    @Override
    public List<PaymentDomain> findByClerkIdOrderByTransactionDateDesc(String clerkId) {
        return queryByClerkId(clerkId);
    }

    private List<PaymentDomain> queryByClerkId(String clerkId) {
        return clerkIdTransactionDateIndex.query(QueryConditional.keyEqualTo(
                        Key.builder()
                                .partitionValue(clerkId)
                                .build()
                ))
                .stream()
                .flatMap(page -> page.items().stream())
                .map(mapper::toDomain)
                .sorted(Comparator.comparing(PaymentDomain::getTransactionDate).reversed())
                .toList();
    }

    @Override
    public List<PaymentDomain> findByClerkIdAndStatusOrderByTransactionDateDesc(String clerkId, String status) {
        String clerkIdStatus = buildClerkIdStatus(clerkId, status);

        return clerkIdStatusTransactionDateIndex.query(QueryConditional.keyEqualTo(
                        Key.builder()
                                .partitionValue(clerkIdStatus).build()
                ))
                .stream()
                .flatMap(page -> page.items().stream())
                .map(mapper::toDomain)
                .sorted(Comparator.comparing(PaymentDomain::getTransactionDate).reversed())
                .toList();
    }

    private String buildClerkIdStatus(String clerkId, String status) {
        return clerkId + "#" + status;
    }

    @Override
    public PaymentDomain save(PaymentDomain paymentDomain) {
        PaymentItem item = mapper.toItem(paymentDomain);

        if (item.getId() == null || item.getId().isBlank()) {
            item.setId(UUID.randomUUID().toString());
        }
        if (item.getTransactionDate() == null) {
            item.setTransactionDate(LocalDateTime.now());
        }

        item.setClerkIdStatus(buildClerkIdStatus(item.getClerkId(), item.getStatus()));

        table.putItem(item);

        return mapper.toDomain(item);
    }

    @Override
    public void deleteByClerkId(String clerkId) {
        queryByClerkId(clerkId).forEach(paymentDomain -> table.deleteItem(
                Key.builder()
                        .partitionValue(paymentDomain.getId())
                        .build()
        ));
    }
}
