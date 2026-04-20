package com.example.backend.mapper;

import com.example.backend.domain.UserCreditsDomain;
import com.example.backend.dto.UserCreditsDTO;
import com.example.backend.repository.dynamodb.usercredits.UserCreditsItem;
import com.example.backend.repository.mongo.document.UserCreditsDocument;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserCreditsMapper {

    UserCreditsDomain toDomain(UserCreditsDocument document);

    UserCreditsDocument toDocument(UserCreditsDomain domain);

    UserCreditsDTO toDto(UserCreditsDomain domain);

    UserCreditsDomain toNewDomain(UserCreditsDTO dto);


    UserCreditsDomain toDomain(UserCreditsItem item);

    UserCreditsItem toItem(UserCreditsDomain domain);

    default void updateDomain(UserCreditsDomain target, UserCreditsDTO source) {
        if (target == null || source == null) {
            return;
        }

        updateFromDto(source, target);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "plan", conditionQualifiedByName = "hasText")
    void updateFromDto(UserCreditsDTO source, @MappingTarget UserCreditsDomain target);

    @Condition
    @Named("hasText")
    default boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
