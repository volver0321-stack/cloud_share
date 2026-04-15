package com.example.backend.repository.mongo.filemetadata;

import com.example.backend.document.FileMetaDataDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface MongoFileMetaDataJpaRepository extends MongoRepository<FileMetaDataDocument, String> {

    List<FileMetaDataDocument> findByClerkId(String clerkId);

    @Override
    void deleteById(String id);

    Long countByClerkId(String clerkId);

    @Override
    <S extends FileMetaDataDocument> S save(S entity);
}
