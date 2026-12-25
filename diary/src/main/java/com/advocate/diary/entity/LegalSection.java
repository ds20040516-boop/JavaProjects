package com.advocate.diary.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Entity
@Table(
        name = "legal_sections",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_legal_section_act_number",
                columnNames = {"act_name", "section_number"}
        )
)
@Getter
@Setter
public class LegalSection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "act_name", nullable = false, length = 100)
    private String actName;

    @NotBlank
    @Column(name = "section_number", nullable = false, length = 40)
    private String sectionNumber;

    @Column(length = 300)
    private String description;

    @PrePersist
    @PreUpdate
    void normalize() {
        if (actName != null) {
            actName = actName.trim().replaceAll("\\s+", " ");
        }
        if (sectionNumber != null) {
            sectionNumber = sectionNumber.trim().replaceAll("\\s+", " ");
        }
        if (description != null) {
            description = description.trim().replaceAll("\\s+", " ");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LegalSection that)) return false;
        return actName != null && sectionNumber != null
                && actName.equalsIgnoreCase(that.actName)
                && sectionNumber.equalsIgnoreCase(that.sectionNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                actName != null ? actName.toLowerCase() : null,
                sectionNumber != null ? sectionNumber.toLowerCase() : null
        );
    }
}
