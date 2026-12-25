package com.advocate.diary.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Entity
@Table(
        name = "legal_cases",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_legal_case_case_number_court",
                columnNames = {"case_number", "court_id"}
        )
)
@Setter
@Getter
public class LegalCase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String caseNumber;

    private String cnrNumber;

    @NotBlank
    private String oppositeParty;

    @Enumerated(EnumType.STRING)
    private ClientSide clientSide;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CaseStatus caseStatus = CaseStatus.ACTIVE;

    private LocalDate nextHearingDate;

    @Enumerated(EnumType.STRING)
    private CaseType caseType;

    // Inside LegalCase.java ("Many LegalCases belong to One Client")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false) // Creates client_id column in legal_cases table
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "court_id", nullable = false)
    private Court court;

    private String currentStage;

    private LocalDate disposalDate;
    private String disposalRemark;

    private BigDecimal totalFee;
    private BigDecimal paidFee;

    @OneToMany(mappedBy = "legalCase", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HearingHistory> hearingHistory = new ArrayList<>();

    public void addHearingHistory(HearingHistory hearingHistory) {
        this.hearingHistory.add(hearingHistory);
        hearingHistory.setLegalCase(this);
    }

    @ManyToMany
    @JoinTable(
            name = "case_sections",
            joinColumns = @JoinColumn(name = "case_id"),
            inverseJoinColumns = @JoinColumn(name = "section_id")
    )
    private Set<LegalSection> legalSections = new HashSet<>();

    @PrePersist
    @PreUpdate
    void normalizeCaseNumber() {
        if (caseNumber != null) {
            caseNumber = caseNumber.trim().toUpperCase(Locale.ROOT);
        }
    }

    public void addLegalSection(LegalSection section) {
        this.legalSections.add(section);
    }

    public void removeLegalSection(LegalSection section) {
        this.legalSections.remove(section);
    }

}
