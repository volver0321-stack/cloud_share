package com.example.backend.mapper;

import com.example.backend.domain.FileMetaDataDomain;
import com.example.backend.dto.FileMetaDataDTO;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class FileMetaDataDomainMapperTest {

    private final FileMetaDataMapper fileMetaDataMapper = Mappers.getMapper(FileMetaDataMapper.class);

    @Test
    void updateDomain_updatesOnlyProvidedFields() {
        FileMetaDataDomain target = FileMetaDataDomain.builder()
                .id("file_1")
                .name("before.pdf")
                .type("application/pdf")
                .size(100L)
                .clerkId("clerk_123")
                .isPublic(false)
                .fileLocation("/before.pdf")
                .uploadedAt(LocalDateTime.of(2026, 4, 12, 10, 0))
                .build();

        FileMetaDataDTO source = FileMetaDataDTO.builder()
                .name("after.pdf")
                .type("")
                .size(200L)
                .isPublic(true)
                .fileLocation(" ")
                .build();

        fileMetaDataMapper.updateDomain(target, source);

        assertThat(target.getName()).isEqualTo("after.pdf");
        assertThat(target.getType()).isEqualTo("application/pdf");
        assertThat(target.getSize()).isEqualTo(200L);
        assertThat(target.getClerkId()).isEqualTo("clerk_123");
        assertThat(target.getIsPublic()).isTrue();
        assertThat(target.getFileLocation()).isEqualTo("/before.pdf");
        assertThat(target.getUploadedAt()).isEqualTo(LocalDateTime.of(2026, 4, 12, 10, 0));
    }
}
