package com.advocate.diary.repository;

import com.advocate.diary.entity.LegalSection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LegalSectionRepository extends JpaRepository<LegalSection, Long> {
    List<LegalSection> findAllByOrderByActNameAscSectionNumberAsc();

    boolean existsByActNameIgnoreCaseAndSectionNumberIgnoreCase(String actName, String sectionNumber);

    List<LegalSection> findBySectionNumberContainingIgnoreCase(String sectionNumber);

    List<LegalSection> findByActNameContainingIgnoreCase(String actName);

    List<LegalSection> findBySectionNumberContainingIgnoreCaseAndActNameContainingIgnoreCase(
            String sectionNumber,
            String actName
    );

}
