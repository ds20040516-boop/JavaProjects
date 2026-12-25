package com.advocate.diary.dto.responsedto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class HearingResponse {
    private Long id;
    private LocalDate hearingDate;
    private String proceedingNote;
    private LocalDate nextGivenDate;
}
