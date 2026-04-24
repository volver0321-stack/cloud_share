package com.example.backend.repository.dynamodb.usercredits;

import com.example.backend.domain.UserCreditsDomain;
import com.example.backend.mapper.UserCreditsMapper;
import com.example.backend.repository.UserCreditsRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.util.Optional;

@Repository
@Profile("aws")
@RequiredArgsConstructor
public class DynamoUserCreditsRepository implements UserCreditsRepository {


    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;
    private final UserCreditsMapper mapper;

    private DynamoDbTable<UserCreditsItem> table;


    @Value("${dynamodb.table-prefix}")
    private String tablePrefix;

    @PostConstruct
    void init() {
        this.table = dynamoDbEnhancedClient.table(
                tablePrefix + "-user-credits",
                TableSchema.fromBean(UserCreditsItem.class)
        );
    }


    @Override
    public Optional<UserCreditsDomain> findByClerkId(String clerkId) {
        UserCreditsItem item = table.getItem(
                Key.builder()
                        .partitionValue(clerkId)
                        .build()
        );

        return Optional.ofNullable(item).map(mapper::toDomain);
    }

    @Override
    public UserCreditsDomain save(UserCreditsDomain credits) {
        UserCreditsItem item = mapper.toItem(credits);

        if (item.getId() == null || item.getId().isBlank()) {
            item.setId(item.getClerkId());
        }

        table.putItem(item);
        return mapper.toDomain(item);
    }

    @Override
    public void deleteByClerkId(String clerkId) {
        table.deleteItem(
                Key.builder()
                        .partitionValue(clerkId)
                        .build()
        );
    }
}
