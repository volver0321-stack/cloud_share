package com.example.backend.service;

import com.example.backend.domain.FileMetaDataDomain;
import com.example.backend.domain.ProfileDomain;
import com.example.backend.dto.FileMetaDataDTO;
import com.example.backend.mapper.FileMetaDataMapper;
import com.example.backend.repository.FileMetaDataRepository;
import org.assertj.core.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;


@ExtendWith(MockitoExtension.class)
class FileMetaDataServiceTest {



    @Mock
    private  FileMetaDataMapper fileMetaDataMapper;
    @Mock
    private  FileMetaDataRepository fileMetaDataRepository;
    @Mock
    private  ProfileService profileService;
    @Mock
    private  UserCreditsService userCreditsService;
    @Mock
    private  FileStorageService fileStorageService;

    @InjectMocks
    private FileMetaDataService fileMetaDataService;

    @Test
    void uploadFileDTO_storesFilesSaveMetadataAndConsumesCredits() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "files",
                "hello.txt",
                "text/plain",
                "hello".getBytes()
        );

        ProfileDomain profile = ProfileDomain.builder()
                .clerkId("clerk_123")
                .build();

        List<FileMetaDataDTO> expectedDTO = List.of(
                FileMetaDataDTO.builder()
                        .name("hello.txt")
                        .fileLocation("uploads/clerk_123/hello.txt")
                        .build()
        );

        given(profileService.getCurrentProfileDomain()).willReturn(profile);
        given(userCreditsService.hasEnoughCredits(1)).willReturn(true);
        given(fileStorageService.store(file,"clerk_123")).willReturn(new StoredFile("uploads/clerk_123/hello.txt"));
        given(fileMetaDataRepository.saveAll(anyList())).willAnswer(invocation -> invocation.getArgument(0));
        given(fileMetaDataMapper.toDto(anyList())).willReturn(expectedDTO);

        List<FileMetaDataDTO> result = fileMetaDataService.uploadFileDTO(new MockMultipartFile[]{file});

        ArgumentCaptor<List<FileMetaDataDomain>> metadataCaptor = ArgumentCaptor.forClass(List.class);
        then(fileMetaDataRepository).should().saveAll(metadataCaptor.capture());
        then(userCreditsService).should().consumeCredits(1);

        List<FileMetaDataDomain> savedMetadata = metadataCaptor.getValue();


        assertThat(savedMetadata).hasSize(1);
        assertThat(savedMetadata.get(0).getClerkId()).isEqualTo("clerk_123");
        assertThat(savedMetadata.get(0).getName()).isEqualTo("hello.txt");
        assertThat(savedMetadata.get(0).getType()).isEqualTo("text/plain");
        assertThat(savedMetadata.get(0).getSize()).isEqualTo(5);
        assertThat(savedMetadata.get(0).getFileLocation()).isEqualTo("uploads/clerk_123/hello.txt");
        assertThat(savedMetadata.get(0).getIsPublic()).isFalse();
        assertThat(savedMetadata.get(0).getUploadedAt()).isNotNull();

        assertThat(result).isSameAs(expectedDTO);

    }

    @Test
    void uploadFileDTO_doesNotStoreFiles_whenCreditsAreInsufficient() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "files",
                "hello.txt",
                "text/plain",
                "hello".getBytes()
        );


        given(profileService.getCurrentProfileDomain()).willReturn(ProfileDomain.builder().clerkId("clerk_123").build());
        given(userCreditsService.hasEnoughCredits(1)).willReturn(false);

        assertThatThrownBy(() -> fileMetaDataService.uploadFileDTO(new MockMultipartFile[]{file})).isInstanceOf(RuntimeException.class).hasMessage("Not enough credits to upload files. Please purchase more credits");

        then(fileStorageService).should(never()).store(any(), any());
        then(fileMetaDataRepository).should(never()).saveAll(anyList());
        then(userCreditsService).should(never()).consumeCredits(anyInt());
    }

    @Test
    void uploadFileDTO_cleansUpStoredFiles_whenMetadataSaveFails() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "files",
                "hello.txt",
                "text/plain",
                "hello".getBytes()
        );


        given(profileService.getCurrentProfileDomain()).willReturn(ProfileDomain.builder().clerkId("clerk_123").build());
        given(userCreditsService.hasEnoughCredits(1)).willReturn(true);
        given(fileStorageService.store(file, "clerk_123")).willReturn(new StoredFile("uploads/clerk_123/hello.txt"));
        given(fileMetaDataRepository.saveAll(anyList())).willThrow(new RuntimeException("db down"));

        assertThatThrownBy(() -> fileMetaDataService.uploadFileDTO(new MockMultipartFile[]{file})).isInstanceOf(RuntimeException.class).hasMessage("db down");

        then(fileStorageService).should().delete("uploads/clerk_123/hello.txt");
        then(fileMetaDataRepository).should().deleteAllByIds(anyList());
        then(userCreditsService).should(never()).consumeCredits(anyInt());
    }

    @Test
    void deleteFile_deletesStoredFileAndMetadata_whenCurrentUserOwnsFile() throws IOException {
        FileMetaDataDomain file = FileMetaDataDomain.builder()
                .id("file_1")
                .clerkId("clerk_123")
                .fileLocation("uploads/clerk_123/hello.txt")
                .build();

        given(profileService.getCurrentProfileDomain())
                .willReturn(ProfileDomain.builder().clerkId("clerk_123").build());
        given(fileMetaDataRepository.findById("file_1")).willReturn(Optional.of(file));

        fileMetaDataService.deleteFile("file_1");

        then(fileStorageService).should().delete("uploads/clerk_123/hello.txt");
        then(fileMetaDataRepository).should().deleteById("file_1");
    }

    @Test
    void deleteFile_doesNotDeleteStoredFile_whenCurrentUserDoesNotOwnFile() throws IOException {
        FileMetaDataDomain file = FileMetaDataDomain.builder()
                .id("file_1")
                .clerkId("other_clerk")
                .fileLocation("uploads/other_clerk/hello.txt")
                .build();

        given(profileService.getCurrentProfileDomain())
                .willReturn(ProfileDomain.builder().clerkId("clerk_123").build());
        given(fileMetaDataRepository.findById("file_1")).willReturn(Optional.of(file));

        assertThatThrownBy(() -> fileMetaDataService.deleteFile("file_1"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("file is not belong to current user");

        then(fileStorageService).should(never()).delete(any());
        then(fileMetaDataRepository).should(never()).deleteById(any());
    }

    @Test
    void getPreviewableFileDomain_returnsPublicFile_withoutCheckingCurrentUser() {
        FileMetaDataDomain file = FileMetaDataDomain.builder()
                .id("file_1")
                .clerkId("other_clerk")
                .isPublic(true)
                .build();

        given(fileMetaDataRepository.findById("file_1")).willReturn(Optional.of(file));

        FileMetaDataDomain result = fileMetaDataService.getPreviewableFileDomain("file_1");

        assertThat(result).isSameAs(file);
        then(profileService).should(never()).getCurrentProfileDomain();
    }

    @Test
    void getPreviewableFileDomain_returnsPrivateFile_whenCurrentUserOwnsFile() {
        FileMetaDataDomain file = FileMetaDataDomain.builder()
                .id("file_1")
                .clerkId("clerk_123")
                .isPublic(false)
                .build();

        given(fileMetaDataRepository.findById("file_1")).willReturn(Optional.of(file));
        given(profileService.getCurrentProfileDomain())
                .willReturn(ProfileDomain.builder().clerkId("clerk_123").build());

        FileMetaDataDomain result = fileMetaDataService.getPreviewableFileDomain("file_1");

        assertThat(result).isSameAs(file);
    }


    @Test
    void getPreviewableFileDomain_throws_whenPrivateFileBelongsToAnotherUser() {
        FileMetaDataDomain file = FileMetaDataDomain.builder()
                .id("file_1")
                .clerkId("other_clerk")
                .isPublic(false)
                .build();

        given(fileMetaDataRepository.findById("file_1")).willReturn(Optional.of(file));
        given(profileService.getCurrentProfileDomain())
                .willReturn(ProfileDomain.builder().clerkId("clerk_123").build());

        assertThatThrownBy(() -> fileMetaDataService.getPreviewableFileDomain("file_1"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("file is not belong to current user");
    }


}