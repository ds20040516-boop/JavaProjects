package com.advocate.diary.controller;

import com.advocate.diary.dto.requestdto.CourtRequest;
import com.advocate.diary.dto.responsedto.CourtResponse;
import com.advocate.diary.entity.CourtCategory;
import com.advocate.diary.service.CourtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/diary/courts")
public class CourtController {
    private final CourtService courtService;

    public CourtController(CourtService courtService) {
        this.courtService = courtService;
    }

    @PostMapping
    public ResponseEntity<CourtResponse> saveCourt(@Valid @RequestBody CourtRequest request) {
        request.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CourtResponse.from(courtService.saveCourt(request.toEntity())));
    }

    @GetMapping
    public ResponseEntity<List<CourtResponse>> getAllCourts() {
        return ResponseEntity.ok(courtService.getAllCourts().stream().map(CourtResponse::from).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourtResponse> getCourtById(@PathVariable Long id) {
        return ResponseEntity.ok(CourtResponse.from(courtService.getCourtById(id)));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<CourtResponse>> getCourtByCategory(@PathVariable CourtCategory category) {
        return ResponseEntity.ok(courtService.getCourtByCategory(category).stream().map(CourtResponse::from).toList());
    }

    @PutMapping
    public ResponseEntity<CourtResponse> updateCourt(@Valid @RequestBody CourtRequest request) {
        return ResponseEntity.ok(CourtResponse.from(courtService.updateCourt(request.toEntity())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourtById(@PathVariable Long id) {
        courtService.deleteCourtById(id);
        return ResponseEntity.noContent().build();
    }
}
