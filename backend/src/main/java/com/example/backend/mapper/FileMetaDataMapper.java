package com.example.backend.mapper;

import com.example.backend.domain.FileMetaDataDomain;
import com.example.backend.dto.FileMetaDataDTO;
import com.example.backend.repository.dynamodb.filemetadata.FileMetaDataItem;
import com.example.backend.repository.mongo.document.FileMetaDataDocument;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface FileMetaDataMapper {

    FileMetaDataDomain toDomain(FileMetaDataDocument document);

    FileMetaDataDocument toDocument(FileMetaDataDomain domain);

    FileMetaDataDTO toDto(FileMetaDataDomain domain);

    FileMetaDataDomain toDomain(FileMetaDataItem item);

    FileMetaDataItem toItem(FileMetaDataDomain domain);

    // review-before-edit: batch upload DTO conversion path
    java.util.List<FileMetaDataDTO> toDto(java.util.List<FileMetaDataDomain> domainList);

    FileMetaDataDomain toNewDomain(FileMetaDataDTO dto);

    default void updateDomain(FileMetaDataDomain target, FileMetaDataDTO source) {
        if (target == null || source == null) {
            return;
        }

        updateFromDto(source, target);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "name", conditionQualifiedByName = "hasText")
    @Mapping(target = "type", conditionQualifiedByName = "hasText")
    @Mapping(target = "clerkId", conditionQualifiedByName = "hasText")
    @Mapping(target = "fileLocation", conditionQualifiedByName = "hasText")
    void updateFromDto(FileMetaDataDTO source, @MappingTarget FileMetaDataDomain target);

    @Condition
    @Named("hasText")
    default boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
