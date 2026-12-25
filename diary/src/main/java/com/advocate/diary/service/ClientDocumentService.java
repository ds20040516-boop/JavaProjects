package com.advocate.diary.service;

import com.advocate.diary.entity.Client;
import com.advocate.diary.entity.ClientDocument;
import com.advocate.diary.entity.DocumentType;
import com.advocate.diary.exception.ResourceNotFoundException;
import com.advocate.diary.repository.ClientDocumentRepository;
import com.advocate.diary.repository.ClientRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
public class ClientDocumentService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "application/pdf"
    );

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            ".jpg", ".jpeg", ".png", ".pdf"
    );

    private final Path baseUploadDir;
    private final ClientRepository clientRepository;
    private final ClientDocumentRepository documentRepository;

    public ClientDocumentService(
            @Value("${app.upload.dir:uploads}") String uploadDir,
            ClientRepository clientRepository,
            ClientDocumentRepository documentRepository) {
        this.baseUploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.clientRepository = clientRepository;
        this.documentRepository = documentRepository;
    }

    @Transactional
    public ClientDocument uploadDocument(Long clientId, DocumentType documentType, MultipartFile file) {
        if (documentType == null) {
            throw new IllegalArgumentException("Document type is required.");
        }
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file cannot be empty.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Only JPEG, PNG, and PDF files are allowed.");
        }

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with ID: " + clientId));

        String cleanDisplayName = StringUtils.cleanPath(
                Objects.requireNonNullElse(file.getOriginalFilename(), "document")
        );
        if (cleanDisplayName.contains("..")) {
            throw new IllegalArgumentException("Invalid file path sequence in filename: " + cleanDisplayName);
        }

        String ext = extractExtension(cleanDisplayName);
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new IllegalArgumentException("Only .jpg, .jpeg, .png, and .pdf extensions are allowed.");
        }

        validateFileSignature(file, contentType);

        String storedName = UUID.randomUUID() + ext;
        String safeName = client.getFullName()
                .trim()
                .replaceAll("[^a-zA-Z0-9]+", "_")
                .replaceAll("^_+|_+$", "");

        String folderName = safeName.isEmpty()
                ? String.valueOf(clientId)
                : clientId + "_" + safeName;

        Path clientDir = baseUploadDir.resolve(folderName).normalize();
        Path targetFile = clientDir.resolve(storedName).normalize();

        if (!targetFile.startsWith(baseUploadDir)) {
            throw new IllegalArgumentException("Invalid target file path.");
        }

        try {
            Files.createDirectories(clientDir);
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new UncheckedIOException("Failed to store file " + cleanDisplayName, ex);
        }

        String relativePath = folderName + "/" + storedName;

        ClientDocument document = new ClientDocument();
        document.setClient(client);
        document.setDocumentType(documentType);
        document.setOriginalFileName(Paths.get(cleanDisplayName).getFileName().toString());
        document.setStoredFilePath(relativePath);
        document.setContentType(contentType);
        document.setFileSize(file.getSize());

        try {
            return documentRepository.saveAndFlush(document);
        } catch (RuntimeException ex) {
            deleteQuietly(targetFile);
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public List<ClientDocument> getClientDocuments(Long clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw new ResourceNotFoundException("Client not found with ID: " + clientId);
        }
        return documentRepository.findByClientIdOrderByUploadedAtDesc(clientId);
    }

    @Transactional(readOnly = true)
    public ClientDocument getDocumentMetadata(Long clientId, Long docId) {
        return documentRepository.findByIdAndClientId(docId, clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with ID: " + docId));
    }

    @Transactional(readOnly = true)
    public Resource loadDocumentFile(ClientDocument doc) {
        Path filePath = resolveSafePath(doc.getStoredFilePath());
        try {
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("Stored file not found on disk.");
            }
            return resource;
        } catch (MalformedURLException ex) {
            throw new IllegalArgumentException("Invalid file URL.", ex);
        }
    }

    @Transactional
    public void deleteDocument(Long clientId, Long docId) {
        ClientDocument doc = getDocumentMetadata(clientId, docId);
        Path filePath = resolveSafePath(doc.getStoredFilePath());

        documentRepository.delete(doc);
        documentRepository.flush();

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    deleteQuietly(filePath);
                }
            });
        } else {
            deleteQuietly(filePath);
        }
    }

    private Path resolveSafePath(String storedRelativePath) {
        Path filePath = baseUploadDir.resolve(storedRelativePath).normalize();
        if (!filePath.startsWith(baseUploadDir)) {
            throw new IllegalArgumentException("Invalid document path.");
        }
        return filePath;
    }

    private static String extractExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < filename.length() - 1) {
            return filename.substring(dotIndex).toLowerCase(Locale.ROOT);
        }
        return "";
    }

    private static void validateFileSignature(MultipartFile file, String contentType) {
        byte[] header = new byte[8];
        int read;
        try (InputStream is = file.getInputStream()) {
            read = is.read(header);
        } catch (IOException ex) {
            throw new UncheckedIOException("Failed to read uploaded file.", ex);
        }

        boolean matches = switch (contentType) {
            case "application/pdf" -> read >= 4
                    && header[0] == 0x25 && header[1] == 0x50
                    && header[2] == 0x44 && header[3] == 0x46; // %PDF
            case "image/jpeg" -> read >= 3
                    && (header[0] & 0xFF) == 0xFF
                    && (header[1] & 0xFF) == 0xD8
                    && (header[2] & 0xFF) == 0xFF;
            case "image/png" -> read == 8
                    && (header[0] & 0xFF) == 0x89 && header[1] == 0x50
                    && header[2] == 0x4E && header[3] == 0x47
                    && header[4] == 0x0D && header[5] == 0x0A
                    && header[6] == 0x1A && header[7] == 0x0A;
            default -> false;
        };

        if (!matches) {
            throw new IllegalArgumentException("File content does not match declared type " + contentType + ".");
        }
    }

    private static void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // Avoid masking the committed transaction or original exception
        }
    }
}
