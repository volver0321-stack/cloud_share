package com.example.backend.service;

import com.example.backend.mapper.FileMetaDataMapper;
import com.example.backend.repository.FileMetaDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FileMetaDataService {
    private final FileMetaDataMapper mapper;
    private final FileMetaDataRepository repo;
    

}
