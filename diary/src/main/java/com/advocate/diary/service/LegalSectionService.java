package com.advocate.diary.service;

import com.advocate.diary.entity.LegalSection;
import com.advocate.diary.exception.DuplicateResourceException;
import com.advocate.diary.exception.ResourceNotFoundException;
import com.advocate.diary.repository.LegalSectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LegalSectionService {
    private final LegalSectionRepository legalSectionRepository;

    public LegalSectionService(LegalSectionRepository legalSectionRepository) {
        this.legalSectionRepository = legalSectionRepository;
    }

    @Transactional
    public LegalSection saveLegalSection(LegalSection legalSection) {
        String actName = normalizeText(legalSection.getActName());
        String sectionNumber = normalizeText(legalSection.getSectionNumber());
        legalSection.setActName(actName);
        legalSection.setSectionNumber(sectionNumber);

        if (legalSectionRepository
                .existsByActNameIgnoreCaseAndSectionNumberIgnoreCase(actName, sectionNumber)) {
            throw new DuplicateResourceException(
                    "Legal section with the same Act Name and Section Number already exists"
            );
        }

        return legalSectionRepository.save(legalSection);
    }

    @Transactional(readOnly = true)
    public LegalSection getLegalSectionById(Long id) {
        return legalSectionRepository
                .findById(id)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Legal Section with id " + id + " not found")
                );
    }

    @Transactional(readOnly = true)
    public List<LegalSection> getAllLegalSection() {
        return legalSectionRepository.findAllByOrderByActNameAscSectionNumberAsc();
    }

    @Transactional(readOnly = true)
    public List<LegalSection> getAllLegalSectionByActAndSection(String sectionNumber, String actName) {
        boolean hasSection = sectionNumber != null && !sectionNumber.isBlank();
        boolean hasAct = actName != null && !actName.isBlank();

        if (!hasSection && !hasAct) {
            return getAllLegalSection();
        }

        if (hasSection && hasAct) {
            return legalSectionRepository
                    .findBySectionNumberContainingIgnoreCaseAndActNameContainingIgnoreCase(
                            sectionNumber.trim(), actName.trim()
                    );
        }
        if (hasSection) {
            return legalSectionRepository.findBySectionNumberContainingIgnoreCase(sectionNumber.trim());
        }
        return legalSectionRepository.findByActNameContainingIgnoreCase(actName.trim());
    }

    @Transactional
    public LegalSection updateLegalSection(LegalSection legalSection) {
        if (legalSection.getId() == null) {
            throw new ResourceNotFoundException("Legal Section id is required for update");
        }

        LegalSection existing = getLegalSectionById(legalSection.getId());
        existing.setActName(normalizeText(legalSection.getActName()));
        existing.setSectionNumber(normalizeText(legalSection.getSectionNumber()));
        existing.setDescription(legalSection.getDescription());

        return legalSectionRepository.saveAndFlush(existing);
    }

    @Transactional
    public void deleteLegalSectionById(Long id) {
        LegalSection existing = getLegalSectionById(id);
        legalSectionRepository.delete(existing);
        legalSectionRepository.flush();
    }

    private static String normalizeText(String value) {
        return value == null ? null : value.trim().replaceAll("\\s+", " ");
    }
}
