package com.advocate.diary.repository;

import com.advocate.diary.entity.Court;
import com.advocate.diary.entity.CourtCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourtRepository extends JpaRepository<Court, Long> {
    List<Court> findAllByOrderByCourtNameAsc();
    List<Court> findByCourtCategoryOrderByCourtNameAsc(CourtCategory courtCategory);

}
