package com.advocate.diary.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegalCaseTests {

    @Test
    void normalizesCaseNumberForConsistentDatabaseUniqueness() {
        LegalCase legalCase = new LegalCase();
        legalCase.setCaseNumber("  ab-123  ");

        legalCase.normalizeCaseNumber();

        assertEquals("AB-123", legalCase.getCaseNumber());
    }
}