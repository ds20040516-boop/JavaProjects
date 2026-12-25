package com.advocate.diary.entity;

import lombok.Getter;

@Getter
public enum CaseType {
    CIVIL("Civil"),
    CRIMINAL("Criminal"),
    FAMILY("Family"),
    PROPERTY("Property"),
    WRIT("Writ"),
    OTHER("Other");

    private final String displayName;

    CaseType(String value) {
        this.displayName = value;
    }
}
