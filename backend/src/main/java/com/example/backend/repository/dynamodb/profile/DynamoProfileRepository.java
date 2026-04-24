package com.example.backend.repository.dynamodb.profile;

import com.example.backend.domain.ProfileDomain;
import com.example.backend.mapper.ProfileMapper;
import com.example.backend.repository.ProfileRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.*;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.time.Instant;
import java.util.Optional;


@Repository
@Profile("aws")
@RequiredArgsConstructor
public class DynamoProfileRepository implements ProfileRepository {

    private static final String EMAIL_INDEX = "email-index";
    private final ProfileMapper mapper;
    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;
    private DynamoDbTable<ProfileItem> table;
    private DynamoDbIndex<ProfileItem> emailIndex;


    @Value("${dynamodb.table-prefix}")
    private String tablePrefix;


    @PostConstruct
    void init() {
        this.table = dynamoDbEnhancedClient.table(
                tablePrefix + "-profiles",
                TableSchema.fromBean(ProfileItem.class)
        );
        this.emailIndex = table.index(EMAIL_INDEX);
    }


    @Override
    public Optional<ProfileDomain> findByEmail(String email) {
        return emailIndex.query(QueryConditional.keyEqualTo(
                Key.builder()
                        .partitionValue(email)
                        .build()
        )).stream().flatMap(page -> page.items().stream()).findFirst().map(mapper::toDomain);
    }

    @Override
    public Optional<ProfileDomain> findByClerkId(String clerkId) {
        ProfileItem item = table.getItem(Key.builder().partitionValue(clerkId).build());

        return Optional.ofNullable(item).map(mapper::toDomain);
    }

    @Override
    public boolean existsByClerkId(String clerkId) {
        return findByClerkId(clerkId).isPresent();
    }

    @Override
    public ProfileDomain save(ProfileDomain profileDomain) {
        ProfileItem item = mapper.toItem(profileDomain);

        if (item.getId() == null || item.getId().isBlank()) {
            item.setId(item.getClerkId());
        }

        if (item.getCreatedAt() == null) {
            item.setCreatedAt(Instant.now());
        }

        table.putItem(item);

        return mapper.toDomain(item);
    }

    @Override
    public void deleteByClerkId(String clerkId) {
        table.deleteItem(
                Key.builder().partitionValue(clerkId).build()
        );
    }
}
