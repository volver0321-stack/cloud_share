package com.example.backend.controller;


import com.example.backend.dto.FileMetaDataDTO;
import com.example.backend.dto.UserCreditsDTO;
import com.example.backend.service.FileMetaDataService;
import com.example.backend.service.FileStorageService;
import com.example.backend.service.UserCreditsService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/files")
public class FileController {

    private final FileMetaDataService fileMetaDataService;
    private final UserCreditsService userCreditsService;
    private final FileStorageService fileStorageService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFiles(@RequestPart("files") MultipartFile[] files) throws IOException {
        Map<String, Object> response = new HashMap<>();
        List<FileMetaDataDTO> list = fileMetaDataService.uploadFileDTO(files);
        UserCreditsDTO finalCredits = userCreditsService.getUserCredit();

        response.put("files", list);
        response.put("remainingCredits", finalCredits.getCredits());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/my")
    public ResponseEntity<?> getFilesForCurrentUser() {
        List<FileMetaDataDTO> files = fileMetaDataService.getFileDTO();
        return ResponseEntity.ok(files);
    }

    @GetMapping("/public/{id}")
    public ResponseEntity<?> getPublicFile(@PathVariable String id) {
        FileMetaDataDTO file = fileMetaDataService.getPublicFileDTO(id);
        return ResponseEntity.ok(file);
    }

    @GetMapping("/public/{id}/download")
    public ResponseEntity<Resource> downloadPublic(@PathVariable String id) throws MalformedURLException {
        // review-before-edit: public downloads must still verify the file is marked public.
        FileMetaDataDTO downloadableFile = fileMetaDataService.getPublicFileDTO(id);
        Path path = Paths.get(downloadableFile.getFileLocation());
        Resource resource = new UrlResource(path.toUri());
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename =\"" + downloadableFile.getName() + "\"")
                .body(resource);
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> download(@PathVariable String id) throws MalformedURLException {
        FileMetaDataDTO downloadableFile = fileMetaDataService.getDownloadableFileDTO(id);
        Resource resource = fileStorageService.load()
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename =\"" + downloadableFile.getName() + "\"")
                .body(resource);
    }

    @GetMapping("/preview/{id}")
    public ResponseEntity<Resource> preview(@PathVariable String id) throws IOException {
        FileMetaDataDTO previewFile = fileMetaDataService.getPreviewableFileDTO(id);
        Resource resource = fileStorageService.load(previewFile.getFileLocation());

        // review-before-edit: preview responses are inline with the stored MIME type.
        return ResponseEntity.ok()
                .contentType(resolveMediaType(previewFile, path))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline()
                        .filename(previewFile.getName(), StandardCharsets.UTF_8)
                        .build()
                        .toString())
                .body(resource);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFile(@PathVariable String id) {
        fileMetaDataService.deleteFile(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/toggle-public")
    public ResponseEntity<?> togglePublic(@PathVariable String id) {
        FileMetaDataDTO file = fileMetaDataService.togglePublicDTO(id);
        return ResponseEntity.ok(file);
    }

    private MediaType resolveMediaType(FileMetaDataDTO file, Path path) throws IOException {
        if (file.getType() != null && !file.getType().isBlank()) {
            return MediaType.parseMediaType(file.getType());
        }

        String probedType = Files.probeContentType(path);
        if (probedType != null && !probedType.isBlank()) {
            return MediaType.parseMediaType(probedType);
        }

        return MediaType.APPLICATION_OCTET_STREAM;
    }

}
