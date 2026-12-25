package com.advocate.diary.repository;

import com.advocate.diary.entity.ClientDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClientDocumentRepository extends JpaRepository<ClientDocument, Long> {
    List<ClientDocument> findByClientIdOrderByUploadedAtDesc(Long clientId);
    Optional<ClientDocument> findByIdAndClientId(Long id, Long clientId);
}
