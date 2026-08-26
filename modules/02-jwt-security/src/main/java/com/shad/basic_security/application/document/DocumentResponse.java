package com.shad.basic_security.application.document;

import com.shad.basic_security.domain.model.Document;

public record DocumentResponse(Long id,
                               Long ownerId,
                               String fileName,
                               String documentType,
                               String description,
                               String storagePath,
                               java.time.LocalDateTime createdAt,
                               java.time.LocalDateTime updatedAt) {
    public static DocumentResponse from(Document document) {
        return new DocumentResponse(
                document.getId(),
                document.getOwnerId(),
                document.getFileName(),
                document.getDocumentType(),
                document.getDescription(),
                document.getStoragePath(),
                document.getCreatedAt(),
                document.getUpdatedAt());
    }
}
