package com.advocate.diary.dto.responsedto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ApplicationDraftResponse {
    private String courtHeader;
    private String caseTitle;
    private String subject;
    private List<String> paragraphs;
    private String dateLine;
    private String signatureBlock;
}
