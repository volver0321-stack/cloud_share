package com.example.backend.repository.dynamodb.filemetadata;


import com.example.backend.domain.FileMetaDataDomain;
import com.example.backend.mapper.FileMetaDataMapper;
import com.example.backend.repository.FileMetaDataRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.*;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Profile("aws")
public class DynamoFileMetaDataRepository implements FileMetaDataRepository {

    private static final String CLERK_ID_UPLOADED_AT_INDEX = "clerkId-uploadedAt-index";

    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;
    private final FileMetaDataMapper mapper;

    @Value("${dynamodb.table-prefix}")
    private String tablePrefix;

    private DynamoDbTable<FileMetaDataItem> table;
    private DynamoDbIndex<FileMetaDataItem> clerkIdUploadedAtIndex;

    @PostConstruct
    void init() {
        this.table = dynamoDbEnhancedClient.table(
                tablePrefix + "-files",
                TableSchema.fromBean(FileMetaDataItem.class)
        );
        this.clerkIdUploadedAtIndex = table.index(CLERK_ID_UPLOADED_AT_INDEX);
    }

    @Override
    public FileMetaDataDomain save(FileMetaDataDomain fileMetaDataDomain) {
        FileMetaDataItem item = mapper.toItem(fileMetaDataDomain);

        if (item.getId() == null || item.getId().isBlank()) {
            item.setId(UUID.randomUUID().toString());
        }

        if (item.getUploadedAt() == null) {
            item.setUploadedAt(LocalDateTime.now());
        }
        table.putItem(item);

        return mapper.toDomain(item);
    }

    @Override
    public List<FileMetaDataDomain> saveAll(List<FileMetaDataDomain> fileMetaDataDomainList) {
        return fileMetaDataDomainList.stream().map(this::save).toList();
    }

    @Override
    public void deleteAllByIds(List<String> ids) {
        ids.forEach(this::deleteById);
    }

    @Override
    public List<FileMetaDataDomain> findByClerkId(String clerkId) {
        return clerkIdUploadedAtIndex.query(QueryConditional.keyEqualTo(
                        Key.builder()
                                .partitionValue(clerkId)
                                .build()
                ))
                .stream()
                .flatMap(page -> page.items().stream())
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<FileMetaDataDomain> findById(String id) {
        FileMetaDataItem item = table.getItem(
                Key.builder()
                        .partitionValue(id)
                        .build()
        );

        return Optional.of(item).map(mapper::toDomain);
    }

    @Override
    public Long countByClerkId(String clerkId) {
        return clerkIdUploadedAtIndex.query(QueryConditional.keyEqualTo(
                        Key.builder()
                                .partitionValue(clerkId).build()
                ))
                .stream()
                .mapToLong(page -> page.items().size())
                .sum();
    }

    @Override
    public void deleteById(String id) {
        table.deleteItem(
                Key.builder()
                        .partitionValue(id)
                        .build()
        );
    }
}
