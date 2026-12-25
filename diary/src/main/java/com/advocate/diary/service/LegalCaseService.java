package com.advocate.diary.service;

import com.advocate.diary.dto.requestdto.CloseCaseRequest;
import com.advocate.diary.dto.requestdto.HearingRequest;
import com.advocate.diary.dto.requestdto.LegalCaseRequest;
import com.advocate.diary.dto.responsedto.CaseDetail;
import com.advocate.diary.dto.responsedto.LegalCaseSummary;
import com.advocate.diary.entity.*;
import com.advocate.diary.exception.DuplicateResourceException;
import com.advocate.diary.exception.ResourceNotFoundException;
import com.advocate.diary.repository.ClientRepository;
import com.advocate.diary.repository.CourtRepository;
import com.advocate.diary.repository.LegalCaseRepository;
import com.advocate.diary.repository.LegalSectionRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Service
public class LegalCaseService {
    private final LegalCaseRepository legalCaseRepository;
    private final ClientRepository clientRepository;
    private final CourtRepository courtRepository;
    private final LegalSectionRepository legalSectionRepository;

    public LegalCaseService(LegalCaseRepository legalCaseRepository,
                            ClientRepository clientRepository,
                            CourtRepository courtRepository,
                            LegalSectionRepository legalSectionRepository
    ) {
        this.legalCaseRepository = legalCaseRepository;
        this.clientRepository = clientRepository;
        this.courtRepository = courtRepository;
        this.legalSectionRepository = legalSectionRepository;
    }

    @Transactional
    public CaseDetail saveNewCase(LegalCaseRequest request) {
        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + request.getClientId()));

        Court court = courtRepository.findById(request.getCourtId())
                .orElseThrow(() -> new ResourceNotFoundException("Court not found with id: " + request.getCourtId()));

        String normalizedCaseNumber = request.getCaseNumber().trim().toUpperCase(Locale.ROOT);
        if (legalCaseRepository.existsByCaseNumberAndCourtId(normalizedCaseNumber, court.getId())) {
            throw new DuplicateResourceException("Case already exists");
        }

        LegalCase legalCase = createLegalCase(request, normalizedCaseNumber, client, court);
        LegalCase savedCase = legalCaseRepository.save(legalCase);
        return CaseDetail.from(savedCase);
    }

    @Transactional(readOnly = true)
    public List<LegalCaseSummary> getTodayAndTomorrowCases(CaseStatus caseStatus,
                                                           LocalDate startDate,
                                                           LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }

        return legalCaseRepository.findTodayAndTomorrow(caseStatus, startDate, endDate)
                .stream()
                .map(LegalCaseSummary::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LegalCaseSummary> getCasesByStatus(CaseStatus caseStatus) {
        if (caseStatus == null) {
            caseStatus = CaseStatus.ACTIVE;
        }

        return legalCaseRepository.findAllByCaseStatusOrderByNextHearingDateAsc(caseStatus)
                .stream()
                .map(LegalCaseSummary::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LegalCaseSummary> searchCases(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getCasesByStatus(CaseStatus.ACTIVE);
        }

        return legalCaseRepository
                .findByKeyword(keyword.trim())
                .stream()
                .map(LegalCaseSummary::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CaseDetail getCaseWithDetails(Long id) {
        return CaseDetail.from(
                legalCaseRepository
                        .findWithDetailsById(id)
                        .orElseThrow(
                                () -> new ResourceNotFoundException("Legal case with id " + id + " not found")
                        )
        );
    }

    @Transactional
    public CaseDetail updateNextHearing(Long caseId, HearingRequest hearingRequest) {
        LegalCase existingCase = legalCaseRepository.findWithDetailsById(caseId)
                .orElseThrow(() -> new ResourceNotFoundException("Case not found"));

        if (existingCase.getCaseStatus() != CaseStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Cannot update hearing on a " + existingCase.getCaseStatus().getDisplayName().toLowerCase(Locale.ROOT) + " case."
            );
        }

        HearingHistory hearingHistory = new HearingHistory();
        hearingHistory.setHearingDate(
                hearingRequest.getHearingDate() != null
                        ? hearingRequest.getHearingDate()
                        : existingCase.getNextHearingDate()
        );
        hearingHistory.setProceedingNote(hearingRequest.getProceedingNote());
        hearingHistory.setNextGivenDate(hearingRequest.getNextHearingDate());

        existingCase.addHearingHistory(hearingHistory);
        existingCase.setNextHearingDate(hearingRequest.getNextHearingDate());

        return CaseDetail.from(legalCaseRepository.saveAndFlush(existingCase));
    }

    @Transactional
    public void closeCase(Long caseId, CloseCaseRequest closeCaseRequest) {
        LegalCase existingCase = legalCaseRepository.findById(caseId)
                .orElseThrow(() -> new ResourceNotFoundException("Case with id " + caseId + " not found"));

        if (existingCase.getCaseStatus() != CaseStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Case is already " + existingCase.getCaseStatus().getDisplayName().toLowerCase(Locale.ROOT) + "."
            );
        }

        existingCase.setCaseStatus(CaseStatus.CLOSED);
        existingCase.setDisposalDate(
                closeCaseRequest.getDisposalDate() == null
                        ? LocalDate.now()
                        : closeCaseRequest.getDisposalDate()
        );
        existingCase.setDisposalRemark(closeCaseRequest.getDisposalRemark());
    }

    private @NonNull LegalCase createLegalCase(
            LegalCaseRequest request,
            String normalizedCaseNumber,
            Client client,
            Court court
    ) {
        LegalCase legalCase = new LegalCase();
        legalCase.setCaseNumber(normalizedCaseNumber);
        legalCase.setCnrNumber(request.getCnrNumber());
        legalCase.setOppositeParty(request.getOppositeParty());
        legalCase.setClientSide(request.getClientSide());
        legalCase.setCaseType(request.getCaseType());
        legalCase.setClient(client);
        legalCase.setCourt(court);
        legalCase.setCurrentStage(request.getCurrentStage());
        legalCase.setNextHearingDate(request.getNextHearingDate());
        legalCase.setTotalFee(request.getTotalFee());
        legalCase.setPaidFee(request.getPaidFee());

        if (request.getNextHearingDate() != null) {
            HearingHistory initial = new HearingHistory();
            initial.setHearingDate(LocalDate.now());
            initial.setProceedingNote("Case registered");
            initial.setNextGivenDate(request.getNextHearingDate());
            legalCase.addHearingHistory(initial);
        }

        if (request.getSectionIds() != null && !request.getSectionIds().isEmpty()) {
            List<LegalSection> sections = legalSectionRepository.findAllById(request.getSectionIds());
            if (sections.size() != request.getSectionIds().size()) {
                throw new ResourceNotFoundException("One or more legal section IDs were not found");
            }
            sections.forEach(legalCase::addLegalSection);
        }

        return legalCase;
    }
}
