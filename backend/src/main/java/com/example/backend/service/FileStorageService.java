package com.example.backend.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface FileStorageService {

    StoredFile store(MultipartFile file, String clerkId) throws IOException;

    Resource load(String fileLocation) throws IOException;

    void delete(String fileLocation) throws IOException;
}