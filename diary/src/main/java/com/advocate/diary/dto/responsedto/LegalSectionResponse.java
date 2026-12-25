package com.advocate.diary.dto.responsedto;

import com.advocate.diary.entity.LegalSection;

public record LegalSectionResponse(Long id, String actName, String sectionNumber, String description) {
    public static LegalSectionResponse from(LegalSection section) {
        return new LegalSectionResponse(
                section.getId(),
                section.getActName(),
                section.getSectionNumber(),
                section.getDescription()
        );
    }
}