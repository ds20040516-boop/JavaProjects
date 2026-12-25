package com.advocate.diary.service;

import com.advocate.diary.entity.Court;
import com.advocate.diary.entity.CourtCategory;
import com.advocate.diary.exception.ResourceNotFoundException;
import com.advocate.diary.repository.CourtRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CourtService {
    private final CourtRepository courtRepository;

    public CourtService(CourtRepository courtRepository) {
        this.courtRepository = courtRepository;
    }

    @Transactional
    public Court saveCourt(Court request) {
        return courtRepository.save(request);
    }

    @Transactional(readOnly = true)
    public List<Court> getAllCourts() {
        return courtRepository.findAllByOrderByCourtNameAsc();
    }

    @Transactional(readOnly = true)
    public List<Court> getCourtByCategory(CourtCategory category) {
        return courtRepository.findByCourtCategoryOrderByCourtNameAsc(category);
    }

    @Transactional(readOnly = true)
    public Court getCourtById(Long id) {
        return courtRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Court not found with id " + id));
    }

    @Transactional
    public Court updateCourt(Court request) {

        if (request.getId() == null || !courtRepository.existsById(request.getId())) {
            throw new ResourceNotFoundException("court not found");
        }

        return courtRepository.save(request);
    }

    @Transactional
    public void deleteCourtById(Long id) {
        if (!courtRepository.existsById(id)) {
            throw new ResourceNotFoundException("Court not found with id " + id);
        }
        courtRepository.deleteById(id);
        courtRepository.flush();
    }
}
