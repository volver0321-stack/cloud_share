package com.example.backend.mapper;

import com.example.backend.document.ProfileDocument;
import com.example.backend.document.UserCreditsDocument;
import com.example.backend.domain.Profile;
import com.example.backend.domain.UserCredits;
import com.example.backend.dto.ProfileDTO;
import com.example.backend.dto.UserCreditsDTO;
import org.springframework.stereotype.Component;

@Component
public class UserCreditsMapper {

    public UserCredits toDomain(UserCreditsDocument document) {
        if (document == null) {
            return null;
        }

        return UserCredits.builder()
                .id(document.getId())
                .clerkId(document.getClerkId())
                .credits(document.getCredits())
                .plan(document.getPlan())
                .build();
    }

    public UserCreditsDocument toDocument(UserCredits domain) {
        if (domain == null) {
            return null;
        }

        return UserCreditsDocument.builder()
                .id(domain.getId())
                .clerkId(domain.getClerkId())
                .credits(domain.getCredits())
                .plan(domain.getPlan())
                .build();
    }

    public UserCreditsDTO toDto(UserCredits domain) {
        if (domain == null) {
            return null;
        }

        return UserCreditsDTO.builder()
                .id(domain.getId())
                .clerkId(domain.getClerkId())
                .credits(domain.getCredits())
                .plan(domain.getPlan())
                .build();
    }

    public UserCredits toNewDomain(UserCreditsDTO dto) {
        if (dto == null) {
            return null;
        }

        return UserCredits.builder()
                .id(dto.getId())
                .clerkId(dto.getClerkId())
                .credits(dto.getCredits())
                .plan(dto.getPlan())
                .build();
    }

    public void updateDomain(UserCredits target, UserCreditsDTO source) {
        if (target == null || source == null) {
            return;
        }

        if (hasInteger(source.getCredits())) {
            target.setCredits(source.getCredits());
        }
        if (hasText(source.getPlan())) {
            target.setPlan(source.getPlan());
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
    private boolean hasInteger(Integer value){return value !=null;}
}
