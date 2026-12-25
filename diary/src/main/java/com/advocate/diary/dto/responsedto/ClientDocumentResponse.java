package com.advocate.diary.dto.responsedto;

import com.advocate.diary.entity.ClientDocument;
import com.advocate.diary.entity.DocumentType;

import java.time.LocalDateTime;

public record ClientDocumentResponse(
        Long id,
        DocumentType documentType,
        String originalFileName,
        String contentType,
        Long fileSize,
        LocalDateTime uploadedAt
) {
    public static ClientDocumentResponse from(ClientDocument document) {
        return new ClientDocumentResponse(
                document.getId(),
                document.getDocumentType(),
                document.getOriginalFileName(),
                document.getContentType(),
                document.getFileSize(),
                document.getUploadedAt()
        );
    }
}