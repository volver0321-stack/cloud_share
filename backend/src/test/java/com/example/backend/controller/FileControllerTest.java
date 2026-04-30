package com.example.backend.controller;

import com.example.backend.dto.FileMetaDataDTO;
import com.example.backend.dto.UserCreditsDTO;
import com.example.backend.security.ClerkJwtAuthFilter;
import com.example.backend.service.FileMetaDataService;
import com.example.backend.service.FileStorageService;
import com.example.backend.service.UserCreditsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(FileController.class)
@AutoConfigureMockMvc(addFilters = false)
class FileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FileMetaDataService fileMetaDataService;

    @MockitoBean
    private UserCreditsService userCreditsService;

    @MockitoBean
    private FileStorageService fileStorageService;

    @MockitoBean
    private ClerkJwtAuthFilter clerkJwtAuthFilter;


    @Test
    void uploadFiles_returnUploadedFilesAndRemainingCredits() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "files",
                "sample.txt",
                MediaType.TEXT_PLAIN_VALUE,
                "hello".getBytes(StandardCharsets.UTF_8)
        );

        FileMetaDataDTO uploadFile = FileMetaDataDTO.builder()
                .id("file_1")
                .name("sample.txt")
                .type("text/plain")
                .size(5L)
                .clerkId("clerk_123")
                .isPublic(false)
                .fileLocation("files/clerk_123/sample.text")
                .uploadedAt(Instant.parse("2026-04-12T00:00:00Z"))
                .build();

        UserCreditsDTO credits = UserCreditsDTO.builder()
                .id("credits_1")
                .clerkId("clerk_123")
                .credits(3)
                .plan("free")
                .build();

        given(fileMetaDataService.uploadFileDTO(any())).willReturn(List.of(uploadFile));
        given(userCreditsService.getUserCredit()).willReturn(credits);
        mockMvc.perform(multipart("/files/upload").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.files[0].id").value("file_1"))
                .andExpect(jsonPath("$.files[0].name").value("sample.txt"))
                .andExpect(jsonPath("$.remainingCredits").value(3));

        then(fileMetaDataService).should().uploadFileDTO(any());
        then(userCreditsService).should().getUserCredit();

    }

    @Test
    void getFilesForCurrentUser() {
    }

    @Test
    void getPublicFile() {
    }

    @Test
    void downloadPublic() {
    }

    @Test
    void download() {
    }

    @Test
    void preview() {
    }

    @Test
    void deleteFile() {
    }

    @Test
    void togglePublic() {
    }
}