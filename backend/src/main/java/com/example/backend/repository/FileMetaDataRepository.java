package com.example.backend.repository;

import com.example.backend.domain.FileMetaDataDomain;

import java.util.List;

public interface FileMetaDataRepository {

    FileMetaDataDomain save(FileMetaDataDomain fileMetaDataDomain);

    // review-before-edit: batch persistence for upload flow
    List<FileMetaDataDomain> saveAll(List<FileMetaDataDomain> fileMetaDataDomainList);

    // review-before-edit: rollback partially persisted batch uploads by known ids
    void deleteAllByIds(List<String> ids);

    List<FileMetaDataDomain> findByClerkId(String clerkId);

    Long countByClerkId(String clerkId);
}
