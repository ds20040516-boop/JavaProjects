package com.advocate.diary.dto.requestdto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
public class CloseCaseRequest {
    private LocalDate disposalDate;

    @NotBlank
    private String disposalRemark;
}
