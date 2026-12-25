package com.advocate.diary.entity;

import lombok.Getter;

@Getter
public enum ClientSide {
    PETITIONER("Petitioner"),
    RESPONDENT("Respondent");

    private final String displayName;

    ClientSide(String displayName) {
        this.displayName = displayName;
    }

}
