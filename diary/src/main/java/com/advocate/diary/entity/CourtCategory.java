package com.advocate.diary.entity;

import lombok.Getter;

@Getter
public enum CourtCategory {
    DISTRICT_COURT("District Court"),
    SESSIONS_COURT("Sessions Court"),
    HIGH_COURT("High Court"),
    SUPREME_COURT("Supreme Court"),
    TRIBUNAL("Tribunal"),
    CONSUMER_FORUM("Consumer Forum"),
    OTHER("Other");

    private final String displayName;

    CourtCategory(String displayName) {
        this.displayName = displayName;
    }

}
