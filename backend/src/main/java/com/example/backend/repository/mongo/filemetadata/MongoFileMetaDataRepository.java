package com.example.backend.repository.mongo.filemetadata;

import com.example.backend.domain.FileMetaDataDomain;
import com.example.backend.mapper.FileMetaDataMapper;
import com.example.backend.repository.FileMetaDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Profile("!aws")
public class MongoFileMetaDataRepository implements FileMetaDataRepository {

    private final MongoFileMetaDataJpaRepository repo;
    private final FileMetaDataMapper mapper;

    @Override
    public FileMetaDataDomain save(FileMetaDataDomain fileMetaDataDomain) {
        return mapper.toDomain(repo.save(mapper.toDocument(fileMetaDataDomain)));
    }

    @Override
    public List<FileMetaDataDomain> saveAll(List<FileMetaDataDomain> fileMetaDataDomainList) {
        return repo.saveAll(fileMetaDataDomainList.stream().map(mapper::toDocument).toList())
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void deleteAllByIds(List<String> ids) {
        repo.deleteAllById(ids);
    }

    @Override
    public List<FileMetaDataDomain> findByClerkId(String clerkId) {
        return repo.findByClerkId(clerkId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<FileMetaDataDomain> findById(String id) {
        return repo.findById(id).map(mapper::toDomain);
    }

    @Override
    public Long countByClerkId(String clerkId) {
        return repo.countByClerkId(clerkId);
    }

    @Override
    public void deleteById(String id) {
        repo.deleteById(id);
    }
}
