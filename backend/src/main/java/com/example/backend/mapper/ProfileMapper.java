package com.example.backend.mapper;

import com.example.backend.domain.ProfileDomain;
import com.example.backend.dto.ProfileDTO;
import com.example.backend.repository.dynamodb.profile.ProfileItem;
import com.example.backend.repository.mongo.document.ProfileDocument;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ProfileMapper {

    ProfileDomain toDomain(ProfileDocument document);

    ProfileDocument toDocument(ProfileDomain profileDomain);

    ProfileDTO toDto(ProfileDomain profileDomain);

    ProfileDomain toNewDomain(ProfileDTO dto);

    ProfileDomain toDomain(ProfileItem item);

    ProfileItem toItem(ProfileDomain profileDomain);

    default void updateDomain(ProfileDomain target, ProfileDTO source) {
        if (target == null || source == null) {
            return;
        }

        updateFromDto(source, target);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "email", conditionQualifiedByName = "hasText")
    @Mapping(target = "firstName", conditionQualifiedByName = "hasText")
    @Mapping(target = "lastName", conditionQualifiedByName = "hasText")
    @Mapping(target = "photoUrl", conditionQualifiedByName = "hasText")
    void updateFromDto(ProfileDTO source, @MappingTarget ProfileDomain target);

    @Condition
    @Named("hasText")
    default boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
