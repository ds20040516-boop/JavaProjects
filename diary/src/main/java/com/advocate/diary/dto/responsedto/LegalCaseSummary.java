package com.advocate.diary.dto.responsedto;

import com.advocate.diary.entity.Client;
import com.advocate.diary.entity.Court;
import com.advocate.diary.entity.LegalCase;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LegalCaseSummary {
    private Long id;
    private String caseNumber;

    private Long clientId;
    private String clientName;
    private String clientPhone;

    private String oppositeParty;
    private String clientSide;

    private Long courtId;
    private String courtName;
    private String courtCategory;

    private String caseType;
    private String currentStage;
    private LocalDate nextHearingDate;
    private String caseStatus;

    public static LegalCaseSummary from(LegalCase legalCase) {
        Client client = legalCase.getClient();
        Court court = legalCase.getCourt();

        return new LegalCaseSummary(
                legalCase.getId(),
                legalCase.getCaseNumber(),
                client.getId(),
                client.getFullName(),
                client.getPhone(),
                legalCase.getOppositeParty(),
                legalCase.getClientSide() != null ? legalCase.getClientSide().getDisplayName() : null,
                court.getId(),
                court.getCourtName(),
                court.getCourtCategory() != null ? court.getCourtCategory().getDisplayName() : null,
                legalCase.getCaseType() != null ? legalCase.getCaseType().getDisplayName() : null,
                legalCase.getCurrentStage(),
                legalCase.getNextHearingDate(),
                legalCase.getCaseStatus() != null ? legalCase.getCaseStatus().getDisplayName() : null
        );
    }
}
