package com.advocate.diary.repository;

import com.advocate.diary.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClientRepository extends JpaRepository<Client, Long> {
    List<Client> findByFullNameContainingIgnoreCaseOrPhoneContaining(String name, String phone);

    boolean existsByFullNameIgnoreCaseAndPhone(String name, String phone);
    boolean existsByFullNameIgnoreCaseAndPhoneAndIdNot(String fullName, String phone, Long id);
}
