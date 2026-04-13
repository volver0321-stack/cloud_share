package com.example.backend.repository;

import com.example.backend.domain.FileMetaData;

import java.util.List;

public interface FileMetaDataRepository {

    FileMetaData save(FileMetaData fileMetaData);

    List<FileMetaData> findByClerkId(String clerkId);

    Long countByClerkId(String clerkId);
}
