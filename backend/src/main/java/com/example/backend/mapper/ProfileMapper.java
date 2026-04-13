package com.example.backend.mapper;

import com.example.backend.domain.Profile;
import com.example.backend.document.ProfileDocument;
import com.example.backend.dto.ProfileDTO;
import org.mapstruct.BeanMapping;
import org.mapstruct.Condition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface ProfileMapper {

    Profile toDomain(ProfileDocument document);

    ProfileDocument toDocument(Profile profile);

    ProfileDTO toDto(Profile profile);

    Profile toNewDomain(ProfileDTO dto);

    default void updateDomain(Profile target, ProfileDTO source) {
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
    void updateFromDto(ProfileDTO source, @MappingTarget Profile target);

    @Condition
    @Named("hasText")
    default boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
