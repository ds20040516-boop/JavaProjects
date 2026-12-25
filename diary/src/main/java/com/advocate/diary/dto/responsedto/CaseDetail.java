package com.advocate.diary.dto.responsedto;

import com.advocate.diary.entity.Client;
import com.advocate.diary.entity.Court;
import com.advocate.diary.entity.LegalCase;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CaseDetail {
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

    private String cnrNumber;
    private String clientFatherOrHusbandName;
    private String clientAddress;
    private String courtRoomOrBench;
    private LocalDate disposalDate;
    private String disposalRemark;
    private List<HearingResponse> hearings;

    private BigDecimal totalFee = BigDecimal.ZERO;
    private BigDecimal paidFee = BigDecimal.ZERO;
    private BigDecimal balanceFee;

    private List<LegalSectionResponse> legalSections;

    public BigDecimal getBalanceFee() {
        BigDecimal safeTotal = totalFee != null ? totalFee : BigDecimal.ZERO;
        BigDecimal safePaid = paidFee != null ? paidFee : BigDecimal.ZERO;
        return safeTotal.subtract(safePaid);
    }

    public static CaseDetail from(LegalCase legalCase) {
        Client client = legalCase.getClient();
        Court court = legalCase.getCourt();

        BigDecimal safeTotal = legalCase.getTotalFee() != null ? legalCase.getTotalFee() : BigDecimal.ZERO;
        BigDecimal safePaid = legalCase.getPaidFee() != null ? legalCase.getPaidFee() : BigDecimal.ZERO;

        List<HearingResponse> hearingList = legalCase.getHearingHistory() == null
                ? Collections.emptyList()
                : legalCase.getHearingHistory().stream()
                .map(h -> new HearingResponse(
                        h.getId(),
                        h.getHearingDate(),
                        h.getProceedingNote(),
                        h.getNextGivenDate()
                ))
                .toList();

        List<LegalSectionResponse> sections = legalCase.getLegalSections() == null
                ? Collections.emptyList()
                : legalCase.getLegalSections().stream().map(LegalSectionResponse::from).toList();

        return new CaseDetail(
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
                legalCase.getCaseStatus() != null ? legalCase.getCaseStatus().getDisplayName() : null,
                legalCase.getCnrNumber(),
                client.getFatherOrHusbandName(),
                client.getAddress(),
                court.getRoomOrBench(),
                legalCase.getDisposalDate(),
                legalCase.getDisposalRemark(),
                hearingList,
                safeTotal,
                safePaid,
                safeTotal.subtract(safePaid),
                sections
        );
    }
}
