package com.advocate.diary.service;

import com.advocate.diary.entity.Client;
import com.advocate.diary.entity.ClientDocument;
import com.advocate.diary.exception.DuplicateResourceException;
import com.advocate.diary.exception.ResourceNotFoundException;
import com.advocate.diary.repository.ClientDocumentRepository;
import com.advocate.diary.repository.ClientRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
public class ClientService {
    private final Path baseUploadDir;
    private final ClientRepository clientRepository;
    private final ClientDocumentRepository documentRepository;

    public ClientService(
            @Value("${app.upload.dir:uploads}") String uploadDir,
            ClientRepository clientRepository,
            ClientDocumentRepository documentRepository
    ) {
        this.baseUploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.clientRepository = clientRepository;
        this.documentRepository = documentRepository;
    }

    @Transactional
    public Client saveClient(Client client) {
        normalizeContactFields(client);

        if (clientRepository.existsByFullNameIgnoreCaseAndPhone(client.getFullName(), client.getPhone())) {
            throw new DuplicateResourceException("Client with name " + client.getFullName() + " already exists");
        }

        return clientRepository.save(client);
    }

    @Transactional(readOnly = true)
    public List<Client> getAllClients() {
        return clientRepository.findAll(Sort.by("fullName").ascending());
    }

    @Transactional(readOnly = true)
    public Client getClientById(Long id) {
        return clientRepository
                .findById(id)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Client with id " + id + " not found")
                );
    }

    @Transactional(readOnly = true)
    public List<Client> searchClients(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllClients();
        }
        String trimmed = keyword.trim();
        return clientRepository.findByFullNameContainingIgnoreCaseOrPhoneContaining(trimmed, trimmed);
    }

    @Transactional
    public Client updateClient(Client client) {
        if (client.getId() == null || !clientRepository.existsById(client.getId())) {
            throw new ResourceNotFoundException("Client with id " + client.getId() + " not found");
        }

        normalizeContactFields(client);

        if (clientRepository.existsByFullNameIgnoreCaseAndPhoneAndIdNot(
                client.getFullName(),
                client.getPhone(),
                client.getId()
        )) {
            throw new DuplicateResourceException("Client with name " + client.getFullName() + " already exists");
        }

        return clientRepository.save(client);
    }

    @Transactional
    public void deleteClientById(Long id) {
        if (!clientRepository.existsById(id)) {
            throw new ResourceNotFoundException("Client with id " + id + " not found");
        }

        List<Path> storedFiles = documentRepository.findByClientIdOrderByUploadedAtDesc(id)
                .stream()
                .map(ClientDocument::getStoredFilePath)
                .map(rel -> baseUploadDir.resolve(rel).normalize())
                .filter(path -> path.startsWith(baseUploadDir))
                .toList();

        clientRepository.deleteById(id);
        clientRepository.flush();

        if (!storedFiles.isEmpty()) {
            if (TransactionSynchronizationManager.isSynchronizationActive()) {
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        storedFiles.forEach(ClientService::deleteQuietly);
                    }
                });
            } else {
                storedFiles.forEach(ClientService::deleteQuietly);
            }
        }
    }

    private static void normalizeContactFields(Client client) {
        if (client.getFullName() != null) {
            client.setFullName(client.getFullName().trim().replaceAll("\\s+", " "));
        }
        if (client.getPhone() != null) {
            String trimmedPhone = client.getPhone().trim();
            client.setPhone(trimmedPhone.isEmpty() ? null : trimmedPhone);
        }
        if (client.getAltPhone() != null) {
            String trimmedAlt = client.getAltPhone().trim();
            client.setAltPhone(trimmedAlt.isEmpty() ? null : trimmedAlt);
        }
    }

    private static void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // Avoid masking a committed transaction
        }
    }
}
