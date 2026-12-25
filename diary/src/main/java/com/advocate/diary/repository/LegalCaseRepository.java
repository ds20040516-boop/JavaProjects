package com.advocate.diary.repository;

import com.advocate.diary.entity.CaseStatus;
import com.advocate.diary.entity.LegalCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LegalCaseRepository extends JpaRepository<LegalCase, Long> {

    boolean existsByCaseNumberAndCourtId(String caseNumber, Long id);

    @Query("SELECT c FROM LegalCase c " +
            "JOIN FETCH c.client " +
            "JOIN FETCH c.court " +
            "WHERE c.caseStatus = :status " +
            "ORDER BY CASE WHEN c.nextHearingDate IS NULL THEN 1 ELSE 0 END, c.nextHearingDate ASC"
    )
    List<LegalCase> findAllByCaseStatusOrderByNextHearingDateAsc(@Param("status") CaseStatus status);

    @Query("SELECT c FROM LegalCase c " +
            "JOIN FETCH c.client " +
            "JOIN FETCH c.court " +
            "WHERE c.caseStatus = :status " +
            "AND c.nextHearingDate BETWEEN :start AND :end " +
            "ORDER BY CASE WHEN c.nextHearingDate IS NULL THEN 1 ELSE 0 END, c.nextHearingDate ASC"
    )
    List<LegalCase> findTodayAndTomorrow(
            @Param("status") CaseStatus status,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );

    @Query("SELECT c FROM LegalCase c " +
            "JOIN FETCH c.client " +
            "JOIN FETCH c.court " +
            "WHERE LOWER(c.caseNumber) " +
            "LIKE LOWER(CONCAT('%', :kw, '%')) OR LOWER(c.oppositeParty) " +
            "LIKE LOWER(CONCAT('%', :kw, '%')) OR LOWER(c.client.fullName) " +
            "LIKE LOWER(CONCAT('%', :kw, '%'))"
    )
    List<LegalCase> findByKeyword(@Param("kw") String kw);

    @Query("""
            SELECT DISTINCT c FROM LegalCase c
            JOIN FETCH c.client
            JOIN FETCH c.court
            LEFT JOIN FETCH c.hearingHistory h
            LEFT JOIN FETCH c.legalSections
            WHERE c.id = :id
            """)
    Optional<LegalCase> findWithDetailsById(@Param("id") Long id);
}
