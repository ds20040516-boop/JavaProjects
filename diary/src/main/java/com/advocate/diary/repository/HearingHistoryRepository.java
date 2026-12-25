package com.advocate.diary.repository;

import com.advocate.diary.entity.HearingHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HearingHistoryRepository extends JpaRepository<HearingHistory, Long> {
    List<HearingHistory> findByLegalCaseIdOrderByHearingDateDesc(Long caseId);
}
