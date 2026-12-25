package com.advocate.diary.dto.requestdto;

import com.advocate.diary.entity.LegalSection;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LegalSectionRequest {
    private Long id;

    @NotBlank
    private String actName;

    @NotBlank
    private String sectionNumber;

    private String description;

    public LegalSection toEntity() {
        LegalSection section = new LegalSection();
        section.setId(id);
        section.setActName(actName);
        section.setSectionNumber(sectionNumber);
        section.setDescription(description);
        return section;
    }
}