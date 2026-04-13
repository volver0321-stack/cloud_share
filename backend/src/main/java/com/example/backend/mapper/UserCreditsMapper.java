package com.example.backend.mapper;

import com.example.backend.domain.UserCredits;
import com.example.backend.document.UserCreditsDocument;
import com.example.backend.dto.UserCreditsDTO;
import org.mapstruct.BeanMapping;
import org.mapstruct.Condition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface UserCreditsMapper {

    UserCredits toDomain(UserCreditsDocument document);

    UserCreditsDocument toDocument(UserCredits domain);

    UserCreditsDTO toDto(UserCredits domain);

    UserCredits toNewDomain(UserCreditsDTO dto);

    default void updateDomain(UserCredits target, UserCreditsDTO source) {
        if (target == null || source == null) {
            return;
        }

        updateFromDto(source, target);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "plan", conditionQualifiedByName = "hasText")
    void updateFromDto(UserCreditsDTO source, @MappingTarget UserCredits target);

    @Condition
    @Named("hasText")
    default boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
