package com.manacommunity.travel.storage;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    StoredFileDto store(MultipartFile file, Long uploadedByUserId);
    default StoredFileDto store(MultipartFile file, Long uploadedByUserId, String customPath) {
        return store(file, uploadedByUserId);
    }
    void delete(Long fileId);
    default boolean isS3() {
        return false;
    }
}
