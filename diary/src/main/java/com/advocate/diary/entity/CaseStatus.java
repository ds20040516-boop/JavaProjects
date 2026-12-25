package com.advocate.diary.entity;

import lombok.Getter;

@Getter
public enum CaseStatus {
    ACTIVE("Active"),
    CLOSED("Closed"),
    DISPOSED("Disposed");

    private final String displayName;

    CaseStatus(String displayName) {
        this.displayName = displayName;
    }
}
