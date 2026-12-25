package com.advocate.diary.dto.requestdto;

import com.advocate.diary.entity.CaseType;
import com.advocate.diary.entity.ClientSide;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class LegalCaseRequest {

    @NotBlank
    private String caseNumber;

    private String cnrNumber;

    @NotBlank
    private String oppositeParty;

    @NotNull
    private ClientSide clientSide;

    @NotNull
    private CaseType caseType;

    @NotNull
    private Long clientId;

    @NotNull
    private Long courtId;

    private String currentStage;
    private LocalDate nextHearingDate;

    @DecimalMin("0.0")
    private BigDecimal totalFee;

    @DecimalMin("0.0")
    private BigDecimal paidFee;
    private Set<Long> sectionIds;

    @AssertTrue(message = "Paid fee cannot exceed total fee")
    public boolean isPaidFeeWithinTotalFee() {
        if (paidFee == null || totalFee == null) {
            return true;
        }
        return paidFee.compareTo(totalFee) <= 0;
    }
}
