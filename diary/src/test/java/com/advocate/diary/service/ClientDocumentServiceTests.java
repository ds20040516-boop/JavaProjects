package com.advocate.diary.service;

import com.advocate.diary.entity.Client;
import com.advocate.diary.entity.ClientDocument;
import com.advocate.diary.entity.DocumentType;
import com.advocate.diary.repository.ClientDocumentRepository;
import com.advocate.diary.repository.ClientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ClientDocumentServiceTests {

    @TempDir
    Path tempDir;

    @Test
    void rejectsSpoofedMimeTypeAndExtensionWhenContentIsNotAllowed() {
        ClientRepository clientRepository = mock(ClientRepository.class);
        ClientDocumentRepository documentRepository = mock(ClientDocumentRepository.class);
        ClientDocumentService service = new ClientDocumentService(
                tempDir.toString(), clientRepository, documentRepository);
        MultipartFile file = new MockMultipartFile(
                "file", "evidence.pdf", "application/pdf", "not a PDF".getBytes());

        assertThrows(IllegalArgumentException.class,
                () -> service.uploadDocument(1L, DocumentType.OTHER, file));
        verifyNoInteractions(clientRepository, documentRepository);
    }

    @Test
    void storesTheDetectedTypeInsteadOfTheClientSuppliedMimeType() throws Exception {
        ClientRepository clientRepository = mock(ClientRepository.class);
        ClientDocumentRepository documentRepository = mock(ClientDocumentRepository.class);
        Client client = new Client();
        client.setId(1L);
        client.setFullName("Test Client");
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(documentRepository.save(any(ClientDocument.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        byte[] pngSignature = {
                (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
        };
        MultipartFile file = new MockMultipartFile(
                "file", "evidence.png", "application/octet-stream", pngSignature);
        ClientDocumentService service = new ClientDocumentService(
                tempDir.toString(), clientRepository, documentRepository);

        ClientDocument saved = service.uploadDocument(1L, DocumentType.OTHER, file);

        assertEquals("image/png", saved.getContentType());
        assertTrue(Files.exists(tempDir.resolve(saved.getStoredFilePath())));
    }
}