package com.advocate.diary.controller;

import com.advocate.diary.dto.requestdto.CloseCaseRequest;
import com.advocate.diary.dto.requestdto.HearingRequest;
import com.advocate.diary.dto.requestdto.LegalCaseRequest;
import com.advocate.diary.dto.responsedto.CaseDetail;
import com.advocate.diary.dto.responsedto.LegalCaseSummary;
import com.advocate.diary.entity.CaseStatus;
import com.advocate.diary.service.LegalCaseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/diary/cases")
public class LegalCaseController {
    private final LegalCaseService legalCaseService;

    public LegalCaseController(LegalCaseService legalCaseService) {
        this.legalCaseService = legalCaseService;
    }

    @PostMapping()
    public ResponseEntity<CaseDetail> saveNewCase(@Valid @RequestBody LegalCaseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(legalCaseService.saveNewCase(request));
    }

    @GetMapping
    public ResponseEntity<List<LegalCaseSummary>> todayCases() {
        return ResponseEntity.ok(
                legalCaseService.getTodayAndTomorrowCases(
                        CaseStatus.ACTIVE,
                        LocalDate.now(),
                        LocalDate.now().plusDays(1)
                )
        );
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<LegalCaseSummary>> getCasesByStatus(@PathVariable CaseStatus status) {
        return ResponseEntity.ok(legalCaseService.getCasesByStatus(status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CaseDetail> getCase(@PathVariable Long id) {
        return ResponseEntity.ok(legalCaseService.getCaseWithDetails(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<LegalCaseSummary>> searchCases(@RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(legalCaseService.searchCases(keyword));
    }

    @PutMapping("/{id}/hearing")
    public ResponseEntity<CaseDetail> updateHearing(@PathVariable Long id,
                                                    @Valid @RequestBody HearingRequest hearingRequest) {
        return ResponseEntity.ok(legalCaseService.updateNextHearing(id, hearingRequest));
    }

    @PutMapping("/{id}/close")
    public ResponseEntity<Void> closeCase(@PathVariable Long id,
                                          @Valid @RequestBody CloseCaseRequest closeCaseRequest) {
        legalCaseService.closeCase(id, closeCaseRequest);
        return ResponseEntity.noContent().build();
    }
}
