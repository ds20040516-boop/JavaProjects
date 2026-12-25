package com.advocate.diary.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "courts",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_court_name_category_location",
                columnNames = {"court_name", "court_category", "city"}
        )
)
@Getter
@Setter
public class Court {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 150)
    private String courtName;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private CourtCategory courtCategory;

    private String roomOrBench;

    @NotBlank
    @Column(nullable = false, length = 120)
    private String city;

    @PrePersist
    @PreUpdate
    void normalize() {
        if (courtName != null) {
            courtName = courtName.trim().replaceAll("\\s+", " ");
        }
        if (city != null) {
            city = city.trim().replaceAll("\\s+", " ");
        }
    }
}
