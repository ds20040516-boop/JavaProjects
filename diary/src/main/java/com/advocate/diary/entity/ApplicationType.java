package com.advocate.diary.entity;

import lombok.Getter;

@Getter
public enum ApplicationType {
    CLIENT_EXEMPTION("Client Exemption"),
    ADJOURNMENT("Adjournment"),
    ADVOCATE_LEAVE("Advocate Leave");

    private final String displayName;

    ApplicationType(String displayName) {
        this.displayName = displayName;
    }

}
