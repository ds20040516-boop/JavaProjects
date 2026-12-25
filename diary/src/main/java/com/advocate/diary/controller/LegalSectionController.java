package com.advocate.diary.controller;

import com.advocate.diary.dto.requestdto.LegalSectionRequest;
import com.advocate.diary.dto.responsedto.LegalSectionResponse;
import com.advocate.diary.service.LegalSectionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/diary/sections")
public class LegalSectionController {
    private final LegalSectionService legalSectionService;

    public LegalSectionController(LegalSectionService legalSectionService) {
        this.legalSectionService = legalSectionService;
    }

    @PostMapping
    public ResponseEntity<LegalSectionResponse> saveSection(@Valid @RequestBody LegalSectionRequest request) {
        request.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(LegalSectionResponse.from(legalSectionService.saveLegalSection(request.toEntity())));
    }

    @GetMapping
    public ResponseEntity<List<LegalSectionResponse>> getSections(
            @RequestParam(required = false) String sectionNumber,
            @RequestParam(required = false) String actName
    ) {
        return ResponseEntity.ok(legalSectionService.getAllLegalSectionByActAndSection(sectionNumber, actName)
                .stream().map(LegalSectionResponse::from).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LegalSectionResponse> getSectionById(@PathVariable Long id) {
        return ResponseEntity.ok(LegalSectionResponse.from(legalSectionService.getLegalSectionById(id)));
    }

    @PutMapping
    public ResponseEntity<LegalSectionResponse> updateSection(@Valid @RequestBody LegalSectionRequest request) {
        return ResponseEntity.ok(LegalSectionResponse.from(legalSectionService.updateLegalSection(request.toEntity())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSectionById(@PathVariable Long id) {
        legalSectionService.deleteLegalSectionById(id);
        return ResponseEntity.noContent().build();
    }
}
