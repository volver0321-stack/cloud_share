package com.example.backend.service;

import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;


@Service
@Profile("!aws")
public class LocalFileStorageService  implements FileStorageService{

    @Override
    public StoredFile store(MultipartFile file, String clerkId) throws IOException {
        Path uploadPath = Paths.get("upload").toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        String fileName = UUID.randomUUID() + "." + StringUtils.getFilenameExtension(file.getOriginalFilename());
        Path targetLocation = uploadPath.resolve(fileName);

        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        return new StoredFile(targetLocation.toString());
    }

    @Override
    public Resource load(String fileLocation) throws IOException {
        Path path = Paths.get(fileLocation);
        return new UrlResource(path.toUri());
    }

    @Override
    public void delete(String fileLocation) throws IOException {
        Files.deleteIfExists(Paths.get(fileLocation));

    }
}
