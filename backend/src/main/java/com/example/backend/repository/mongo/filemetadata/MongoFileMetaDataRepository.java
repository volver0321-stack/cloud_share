package com.example.backend.repository.mongo.filemetadata;

import com.example.backend.domain.FileMetaData;
import com.example.backend.mapper.FileMetaDataMapper;
import com.example.backend.repository.FileMetaDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class MongoFileMetaDataRepository implements FileMetaDataRepository {

    private final MongoFileMetaDataJpaRepository repo;
    private final FileMetaDataMapper mapper;

    @Override
    public FileMetaData save(FileMetaData fileMetaData) {
        return mapper.toDomain(repo.save(mapper.toDocument(fileMetaData)));
    }

    @Override
    public List<FileMetaData> findByClerkId(String clerkId) {
        return repo.findByClerkId(clerkId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Long countByClerkId(String clerkId) {
        return repo.countByClerkId(clerkId);
    }
}
