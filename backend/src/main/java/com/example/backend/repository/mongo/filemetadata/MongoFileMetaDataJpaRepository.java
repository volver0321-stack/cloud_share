package com.example.backend.repository.mongo.filemetadata;

import com.example.backend.document.FileMetaDataDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface MongoFileMetaDataJpaRepository extends MongoRepository<FileMetaDataDocument, String> {

    List<FileMetaDataDocument> findByClerkId(String clerkId);

    Long countByClerkId(String clerkId);
}
