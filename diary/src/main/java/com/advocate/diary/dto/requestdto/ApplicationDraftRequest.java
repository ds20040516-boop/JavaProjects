package com.advocate.diary.dto.requestdto;
import com.advocate.diary.entity.ApplicationType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ApplicationDraftRequest {
    @NotNull
    private ApplicationType applicationType;
    private LocalDate applicationDate;
    private String reason;
    private LocalDate requestedNextDate;

    @Pattern(
            regexp = "(?i)^(hi|hindi|en|english)$",
            message = "Language must be 'hi' or 'en'"
    )
    private String language = "hi";
}