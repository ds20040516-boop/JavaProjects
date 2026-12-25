package com.advocate.diary.dto.responsedto;

import com.advocate.diary.entity.Court;
import com.advocate.diary.entity.CourtCategory;

public record CourtResponse(
        Long id,
        String courtName,
        CourtCategory courtCategory,
        String roomOrBench,
        String city
) {
    public static CourtResponse from(Court court) {
        return new CourtResponse(
                court.getId(),
                court.getCourtName(),
                court.getCourtCategory(),
                court.getRoomOrBench(),
                court.getCity()
        );
    }
}