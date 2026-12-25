package com.advocate.diary.dto.requestdto;

import com.advocate.diary.entity.Court;
import com.advocate.diary.entity.CourtCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourtRequest {
    private Long id;

    @NotBlank
    private String courtName;

    @NotNull
    private CourtCategory courtCategory;

    private String roomOrBench;

    @NotBlank
    private String city;

    public Court toEntity() {
        Court court = new Court();
        court.setId(id);
        court.setCourtName(courtName);
        court.setCourtCategory(courtCategory);
        court.setRoomOrBench(roomOrBench);
        court.setCity(city);
        return court;
    }
}