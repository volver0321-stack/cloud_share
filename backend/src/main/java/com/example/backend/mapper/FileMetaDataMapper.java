package com.example.backend.mapper;

import com.example.backend.document.FileMetaDataDocument;
import com.example.backend.domain.FileMetaData;
import com.example.backend.dto.FileMetaDataDTO;
import org.mapstruct.BeanMapping;
import org.mapstruct.Condition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface FileMetaDataMapper {

    FileMetaData toDomain(FileMetaDataDocument document);

    FileMetaDataDocument toDocument(FileMetaData domain);

    FileMetaDataDTO toDto(FileMetaData domain);

    FileMetaData toNewDomain(FileMetaDataDTO dto);

    default void updateDomain(FileMetaData target, FileMetaDataDTO source) {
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
    void updateFromDto(FileMetaDataDTO source, @MappingTarget FileMetaData target);

    @Condition
    @Named("hasText")
    default boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
