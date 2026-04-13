package com.example.backend.service;

import com.example.backend.domain.FileMetaDataDomain;
import com.example.backend.domain.ProfileDomain;
import com.example.backend.dto.FileMetaDataDTO;
import com.example.backend.mapper.FileMetaDataMapper;
import com.example.backend.repository.FileMetaDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileMetaDataService {
    private final FileMetaDataMapper fileMetaDataMapper;
    private final FileMetaDataRepository fileMetaDataRepository;
    private final ProfileService profileService;
    private final UserCreditsService userCreditsService;


    public List<FileMetaDataDomain> uploadFilesDomain(MultipartFile[] files) throws IOException {

        ProfileDomain currentProfileDomain = profileService.getCurrentProfileDomain();
        List<FileMetaDataDomain> fileMetaDataDomainList = new ArrayList<>();
        List<Path> copiedPaths = new ArrayList<>();

        if (!userCreditsService.hasEnoughCredits(files.length)) {
            throw new RuntimeException("Not enough credits to upload files. Plese purchase more credits");
        }

        Path uploadPath = Paths.get("upload").toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);


        try {
            for (MultipartFile file : files) {
                String fileName = UUID.randomUUID() + "." + StringUtils.getFilename(file.getOriginalFilename());
                Path targetLocation = uploadPath.resolve(fileName);
                Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
                copiedPaths.add(targetLocation);

                FileMetaDataDomain fileMetaDataDomain = FileMetaDataDomain.builder()
                        .id(UUID.randomUUID().toString())
                        .fileLocation(targetLocation.toString())
                        .name(file.getOriginalFilename())
                        .size(file.getSize())
                        .type(file.getContentType())
                        .clerkId(currentProfileDomain.getClerkId())
                        .isPublic(false)
                        .uploadedAt(LocalDateTime.now())
                        .build();

                fileMetaDataDomainList.add(fileMetaDataDomain);
            }

            List<FileMetaDataDomain> savedFileMetaDataDomainList = fileMetaDataRepository.saveAll(fileMetaDataDomainList);
            // review-before-edit: consume credits only after the batch has been persisted
            userCreditsService.consumeCredits(savedFileMetaDataDomainList.size());
            return savedFileMetaDataDomainList;
        } catch (IOException exception) {
            cleanupCopiedFiles(copiedPaths);
            throw exception;
        } catch (RuntimeException exception) {
            cleanupPersistedBatch(fileMetaDataDomainList);
            cleanupCopiedFiles(copiedPaths);
            throw exception;
        }
    }


    public List<FileMetaDataDTO> uploadFileDTO(MultipartFile[] files) throws IOException {
        return fileMetaDataMapper.toDto(uploadFilesDomain(files));
    }

    private void cleanupPersistedBatch(List<FileMetaDataDomain> fileMetaDataDomainList) {
        fileMetaDataRepository.deleteAllByIds(fileMetaDataDomainList.stream().map(FileMetaDataDomain::getId).toList());
    }

    private void cleanupCopiedFiles(List<Path> copiedPaths) throws IOException {
        IOException cleanupException = null;
        for (Path copiedPath : copiedPaths) {
            try {
                Files.deleteIfExists(copiedPath);
            } catch (IOException exception) {
                if (cleanupException == null) {
                    cleanupException = exception;
                } else {
                    cleanupException.addSuppressed(exception);
                }
            }
        }

        if (cleanupException != null) {
            throw cleanupException;
        }
    }
}
