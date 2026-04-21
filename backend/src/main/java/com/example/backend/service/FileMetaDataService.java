package com.example.backend.service;

import com.example.backend.domain.FileMetaDataDomain;
import com.example.backend.domain.ProfileDomain;
import com.example.backend.dto.FileMetaDataDTO;
import com.example.backend.mapper.FileMetaDataMapper;
import com.example.backend.repository.FileMetaDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileMetaDataService {
    private final FileMetaDataMapper fileMetaDataMapper;
    private final FileMetaDataRepository fileMetaDataRepository;
    private final ProfileService profileService;
    private final UserCreditsService userCreditsService;
    private final FileStorageService fileStorageService;


    public List<FileMetaDataDomain> uploadFilesDomain(MultipartFile[] files) throws IOException {

        ProfileDomain currentProfileDomain = profileService.getCurrentProfileDomain();
        List<FileMetaDataDomain> fileMetaDataDomainList = new ArrayList<>();
        List<String> storedFileLocations = new ArrayList<>();

        if (!userCreditsService.hasEnoughCredits(files.length)) {
            throw new RuntimeException("Not enough credits to upload files. Plese purchase more credits");
        }



        try {
            for (MultipartFile file : files) {
                StoredFile storedFile = fileStorageService.store(file, currentProfileDomain.getClerkId());
                storedFileLocations.add(storedFile.fileLocation());

                FileMetaDataDomain fileMetaDataDomain = FileMetaDataDomain.builder()
                        .id(UUID.randomUUID().toString())
                        .fileLocation(storedFile.fileLocation())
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
            savedFileMetaDataDomainList.forEach(file -> log.info("File Upload upload: clerkId = {} ,fileLocation = {}", file.getClerkId(), file.getFileLocation()));
            // review-before-edit: consume credits only after the batch has been persisted
            userCreditsService.consumeCredits(savedFileMetaDataDomainList.size());
            return savedFileMetaDataDomainList;
        } catch (IOException exception) {
            cleanupStoredFiles(storedFileLocations);
            throw exception;
        } catch (RuntimeException exception) {
            cleanupPersistedBatch(fileMetaDataDomainList);
            cleanupStoredFiles(storedFileLocations);
            throw exception;
        }
    }


    public List<FileMetaDataDTO> uploadFileDTO(MultipartFile[] files) throws IOException {
        return fileMetaDataMapper.toDto(uploadFilesDomain(files));
    }

    public List<FileMetaDataDomain> getFileDomain() {
        ProfileDomain currentProfile = profileService.getCurrentProfileDomain();
        return fileMetaDataRepository.findByClerkId(currentProfile.getClerkId());
    }

    public List<FileMetaDataDTO> getFileDTO() {
        return fileMetaDataMapper.toDto(getFileDomain());
    }

    private void cleanupPersistedBatch(List<FileMetaDataDomain> fileMetaDataDomainList) {
        fileMetaDataRepository.deleteAllByIds(fileMetaDataDomainList.stream().map(FileMetaDataDomain::getId).toList());
    }

    public FileMetaDataDomain getPublicFileDomain(String id) {
        Optional<FileMetaDataDomain> fileOptional = fileMetaDataRepository.findById(id);
        if (fileOptional.isEmpty() || !fileOptional.get().getIsPublic()) {
            throw new RuntimeException("Unable to get the file");
        }

        return fileOptional.get();
    }

    public FileMetaDataDTO getPublicFileDTO(String id) {
        return fileMetaDataMapper.toDto(getPublicFileDomain(id));
    }

    private void cleanupStoredFiles(List<String> storedFileLocations) throws IOException {
        IOException cleanupException = null;
        for (String fileLocation : storedFileLocations) {
            try {
                fileStorageService.delete(fileLocation);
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

    public FileMetaDataDomain getDownloadableFileDomain(String id) {
        return fileMetaDataRepository.findById(id).orElseThrow(() -> new RuntimeException("file not found"));
    }

    public FileMetaDataDTO getDownloadableFileDTO(String id) {
        return fileMetaDataMapper.toDto(getDownloadableFileDomain(id));
    }

    public FileMetaDataDomain getPreviewableFileDomain(String id) {
        FileMetaDataDomain fileMetaDataDomain = fileMetaDataRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("file not found"));

        if (Boolean.TRUE.equals(fileMetaDataDomain.getIsPublic())) {
            return fileMetaDataDomain;
        }

        ProfileDomain currentProfileDomain = profileService.getCurrentProfileDomain();
        if (!fileMetaDataDomain.getClerkId().equals(currentProfileDomain.getClerkId())) {
            throw new RuntimeException("file is not belong to current user");
        }

        return fileMetaDataDomain;

    }

    public FileMetaDataDTO getPreviewableFileDTO(String id) {
        return fileMetaDataMapper.toDto(getPreviewableFileDomain(id));
    }

    public void deleteFile(String id) {
        try {
            ProfileDomain currentProfileDomain = profileService.getCurrentProfileDomain();
            FileMetaDataDomain fileMetaDataDomain = fileMetaDataRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("file not found"));
            if (!fileMetaDataDomain.getClerkId().equals(currentProfileDomain.getClerkId())) {
                throw new RuntimeException("file is not belong to current user");
            }

            fileStorageService.delete(fileMetaDataDomain.getFileLocation());

            fileMetaDataRepository.deleteById(id);
        } catch (IOException e) {
            throw new RuntimeException("Error deleting the file");
        }
    }

    public void deleteFilesByClerkId(String clerkId) {
        List<FileMetaDataDomain> files = fileMetaDataRepository.findByClerkId(clerkId);
        log.info("Deleting files for deleted account: clerkId={}, count={}", clerkId, files.size());

        files.forEach(file -> {
            try {
                fileStorageService.delete(file.getFileLocation());
            } catch (IOException e) {
                log.warn("Failed to delete stored file for deleted account: clerkId={}, fileId={}", clerkId, file.getId(), e);
            }
        });

        fileMetaDataRepository.deleteAllByIds(files.stream().map(FileMetaDataDomain::getId).toList());
    }

    public FileMetaDataDomain togglePublicDomain(String id) {
        ProfileDomain currentProfileDomain = profileService.getCurrentProfileDomain();

        FileMetaDataDomain fileMetaDataDomain = fileMetaDataRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found"));

        if (!fileMetaDataDomain.getClerkId().equals(currentProfileDomain.getClerkId())) {
            throw new RuntimeException("file is not belong to current user");
        }

        fileMetaDataDomain.setIsPublic(!Boolean.TRUE.equals(fileMetaDataDomain.getIsPublic()));
        return fileMetaDataRepository.save(fileMetaDataDomain);
    }

    public FileMetaDataDTO togglePublicDTO(String id) {
        return fileMetaDataMapper.toDto(togglePublicDomain(id));
    }


}
