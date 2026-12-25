package com.advocate.diary.entity;

import lombok.Getter;

@Getter
public enum DocumentType {
    AADHAAR("Aadhaar Card"),
    PAN("PAN Card"),
    PHOTO("Passport Photo"),
    VAKALATNAMA("Vakalatnama"),
    FIR_COPY("FIR / Complaint Copy"),
    ORDER_COPY("Court Order Copy"),
    OTHER("Other Document");

    private final String displayName;

    DocumentType(String displayName) {
        this.displayName = displayName;
    }
}
