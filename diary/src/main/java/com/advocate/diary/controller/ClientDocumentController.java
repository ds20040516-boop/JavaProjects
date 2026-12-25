package com.advocate.diary.controller;

import com.advocate.diary.dto.responsedto.ClientDocumentResponse;
import com.advocate.diary.entity.ClientDocument;
import com.advocate.diary.entity.DocumentType;
import com.advocate.diary.service.ClientDocumentService;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/diary/clients/{clientId}/documents")
public class ClientDocumentController {

    private static final Set<String> INLINE_SAFE_TYPES = Set.of(
            MediaType.IMAGE_JPEG_VALUE,
            MediaType.IMAGE_PNG_VALUE,
            MediaType.APPLICATION_PDF_VALUE
    );

    private final ClientDocumentService documentService;

    public ClientDocumentController(ClientDocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ClientDocumentResponse> uploadDocument(
            @PathVariable Long clientId,
            @RequestParam DocumentType documentType,
            @RequestParam("file") MultipartFile file
    ) {
        ClientDocument saved = documentService.uploadDocument(clientId, documentType, file);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ClientDocumentResponse.from(saved));
    }

    @GetMapping
    public ResponseEntity<List<ClientDocumentResponse>> getClientDocuments(@PathVariable Long clientId) {
        List<ClientDocumentResponse> documents = documentService.getClientDocuments(clientId)
                .stream()
                .map(ClientDocumentResponse::from)
                .toList();
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/{docId}/download")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long clientId,
            @PathVariable Long docId
    ) {
        ClientDocument doc = documentService.getDocumentMetadata(clientId, docId);
        Resource resource = documentService.loadDocumentFile(doc);

        MediaType mediaType = resolveMediaType(doc.getContentType());
        boolean inlineAllowed = INLINE_SAFE_TYPES.contains(mediaType.toString());

        ContentDisposition disposition = (inlineAllowed
                ? ContentDisposition.inline()
                : ContentDisposition.attachment())
                .filename(doc.getOriginalFileName(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(resource);
    }

    @DeleteMapping("/{docId}")
    public ResponseEntity<Void> deleteDocument(
            @PathVariable Long clientId,
            @PathVariable Long docId
    ) {
        documentService.deleteDocument(clientId, docId);
        return ResponseEntity.noContent().build();
    }

    private static MediaType resolveMediaType(String rawContentType) {
        if (rawContentType == null || rawContentType.isBlank()) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
        try {
            return MediaType.parseMediaType(rawContentType);
        } catch (InvalidMediaTypeException ex) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }
}
