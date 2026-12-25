package com.advocate.diary.dto.requestdto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
public class HearingRequest {
    private LocalDate hearingDate;

    @NotBlank
    private String proceedingNote;

    @NotNull
    @FutureOrPresent
    private LocalDate nextHearingDate;

    @AssertTrue(message = "Next hearing date cannot be before the hearing date")
    public boolean isNextHearingAfterHearing() {
        return hearingDate == null || nextHearingDate == null || !nextHearingDate.isBefore(hearingDate);
    }
}
