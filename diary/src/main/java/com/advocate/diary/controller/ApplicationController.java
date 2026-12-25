package com.advocate.diary.controller;

import com.advocate.diary.dto.requestdto.ApplicationDraftRequest;
import com.advocate.diary.dto.responsedto.ApplicationDraftResponse;
import com.advocate.diary.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/diary")
public class ApplicationController {
    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping("/cases/{caseId}/applications")
    public ResponseEntity<ApplicationDraftResponse> generateCaseApplication(
            @PathVariable Long caseId,
            @Valid @RequestBody ApplicationDraftRequest request
    ) {
        return ResponseEntity.ok(applicationService.generateCaseApplication(caseId, request));
    }

    @PostMapping("/courts/{courtId}/leave-note")
    public ResponseEntity<ApplicationDraftResponse> generateAdvocateLeave(
            @PathVariable Long courtId,
            @Valid @RequestBody ApplicationDraftRequest request
    ) {
        return ResponseEntity.ok(applicationService.generateAdvocateLeave(courtId, request));
    }
}
