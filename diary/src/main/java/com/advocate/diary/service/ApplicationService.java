package com.advocate.diary.service;

import com.advocate.diary.dto.requestdto.ApplicationDraftRequest;
import com.advocate.diary.dto.responsedto.ApplicationDraftResponse;
import com.advocate.diary.entity.*;
import com.advocate.diary.exception.ResourceNotFoundException;
import com.advocate.diary.repository.CourtRepository;
import com.advocate.diary.repository.LegalCaseRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class ApplicationService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final LegalCaseRepository legalCaseRepository;
    private final CourtRepository courtRepository;
    private final String advocateName;
    private final String enrollmentNo;
    private final String chamberAddress;

    public ApplicationService(
            LegalCaseRepository legalCaseRepository,
            CourtRepository courtRepository,
            @Value("${app.advocate.name:Advocate}") String advocateName,
            @Value("${app.advocate.enrollment-no:}") String enrollmentNo,
            @Value("${app.advocate.chamber-address:}") String chamberAddress
    ) {
        this.legalCaseRepository = legalCaseRepository;
        this.courtRepository = courtRepository;
        this.advocateName = advocateName;
        this.enrollmentNo = enrollmentNo;
        this.chamberAddress = chamberAddress;
    }

    @Transactional(readOnly = true)
    public ApplicationDraftResponse generateCaseApplication(Long caseId, ApplicationDraftRequest request) {
        if (request.getApplicationType() == ApplicationType.ADVOCATE_LEAVE) {
            throw new IllegalArgumentException(
                    "Use the court-level advocate leave endpoint for ADVOCATE_LEAVE."
            );
        }

        LegalCase legalCase = legalCaseRepository.findWithDetailsById(caseId)
                .orElseThrow(() -> new ResourceNotFoundException("Legal case with id " + caseId + " not found"));

        boolean hindi = isHindi(request.getLanguage());
        Court court = legalCase.getCourt();
        Client client = legalCase.getClient();
        LocalDate appDate = request.getApplicationDate() != null
                ? request.getApplicationDate()
                : LocalDate.now();
        String formattedDate = appDate.format(DATE_FORMAT);

        String courtHeader = buildCourtHeader(court, hindi);
        String caseTitle = buildCaseTitle(legalCase, client, hindi);
        String sectionsText = buildSectionsLine(legalCase, hindi);

        if (request.getApplicationType() == ApplicationType.CLIENT_EXEMPTION) {
            if (hindi) {
                String reason = hasText(request.getReason())
                        ? request.getReason().trim()
                        : "अपरिहार्य व्यक्तिगत/पारिवारिक कारणों";

                String subject = "प्रार्थना-पत्र बाबत आज दिनांक " + formattedDate
                        + " को व्यक्तिगत उपस्थिति से छूट प्रदान किए जाने हेतु" + sectionsText;

                List<String> paragraphs = List.of(
                        "1. यह कि उपरोक्त वाद आज दिनांक " + formattedDate + " को माननीय न्यायालय के समक्ष नियत है।",
                        "2. यह कि प्रार्थी (" + client.getFullName() + ") " + reason
                                + " के कारण आज माननीय न्यायालय में व्यक्तिगत रूप से उपस्थित होने में असमर्थ है।",
                        "3. यह कि प्रार्थी की अनुपस्थिति सद्भाविक एवं अनैच्छिक है तथा प्रार्थी माननीय न्यायालय द्वारा नियत अगली तिथि पर उपस्थित होने का वचन देता है।",
                        "अतः माननीय न्यायालय से विनम्र प्रार्थना है कि आज दिनांक " + formattedDate
                                + " को प्रार्थी की व्यक्तिगत उपस्थिति अधिवक्ता के माध्यम से क्षमा/मुक्त करने की कृपा करें।"
                );

                return new ApplicationDraftResponse(
                        courtHeader,
                        caseTitle,
                        subject,
                        paragraphs,
                        "दिनांक: " + formattedDate,
                        buildSignatureBlock(true)
                );
            }

            String reason = hasText(request.getReason())
                    ? request.getReason().trim()
                    : "unavoidable personal/domestic circumstances";

            String subject = "Application for exemption from personal appearance for today ("
                    + formattedDate + ")" + sectionsText;

            List<String> paragraphs = List.of(
                    "1. That the above-noted matter is fixed before this Honourable Court today, i.e., "
                            + formattedDate + ".",
                    "2. That the applicant (" + client.getFullName()
                            + ") is unable to attend this Honourable Court personally today due to "
                            + reason + ".",
                    "3. That the absence of the applicant is bona fide and unintentional, and the applicant undertakes to appear on the next date fixed by this Honourable Court.",
                    "It is, therefore, respectfully prayed that this Honourable Court may kindly exempt the personal appearance of the applicant for today through counsel."
            );

            return new ApplicationDraftResponse(
                    courtHeader,
                    caseTitle,
                    subject,
                    paragraphs,
                    "Date: " + formattedDate,
                    buildSignatureBlock(false)
            );
        }

        if (hindi) {
            String reason = hasText(request.getReason())
                    ? request.getReason().trim()
                    : "कुछ आवश्यक अभिलेख/निर्देश अभी अपेक्षित हैं";

            String requestedDateText = request.getRequestedNextDate() != null
                    ? "दिनांक " + request.getRequestedNextDate().format(DATE_FORMAT) + " तक"
                    : "किसी अन्य उपयुक्त तिथि तक";

            String subject = "प्रार्थना-पत्र बाबत वाद संख्या " + legalCase.getCaseNumber()
                    + " में सुनवाई स्थगित (मुल्तवी) किए जाने हेतु" + sectionsText;

            List<String> paragraphs = List.of(
                    "1. यह कि उपरोक्त वाद माननीय न्यायालय के समक्ष दिनांक " + formattedDate + " को सुनवाई हेतु सूचीबद्ध है।",
                    "2. यह कि प्रार्थी अल्प स्थगन का निवेदन करता है क्योंकि " + reason + "।",
                    "3. यह कि यह प्रार्थना-पत्र न्यायहित में एवं सद्भावपूर्वक प्रस्तुत किया जा रहा है, न कि कार्यवाही में विलंब करने के उद्देश्य से।",
                    "अतः माननीय न्यायालय से विनम्र निवेदन है कि उपरोक्त वाद की सुनवाई "
                            + requestedDateText + " स्थगित करने की कृपा करें।"
            );

            return new ApplicationDraftResponse(
                    courtHeader,
                    caseTitle,
                    subject,
                    paragraphs,
                    "दिनांक: " + formattedDate,
                    buildSignatureBlock(true)
            );
        }

        String reason = hasText(request.getReason())
                ? request.getReason().trim()
                : "certain necessary documents/instructions are still awaited";

        String requestedDateText = request.getRequestedNextDate() != null
                ? " to " + request.getRequestedNextDate().format(DATE_FORMAT)
                : " to any convenient date";

        String subject = "Application for adjournment in Case No. " + legalCase.getCaseNumber() + sectionsText;

        List<String> paragraphs = List.of(
                "1. That the above-noted case is listed before this Hon'ble Court on "
                        + formattedDate + ".",
                "2. That the applicant respectfully seeks a short adjournment because " + reason + ".",
                "3. That this request is made bona fide in the interest of justice and not to delay proceedings.",
                "It is, therefore, humbly prayed that this Honourable Court may kindly adjourn the hearing"
                        + requestedDateText + "."
        );

        return new ApplicationDraftResponse(
                courtHeader,
                caseTitle,
                subject,
                paragraphs,
                "Date: " + formattedDate,
                buildSignatureBlock(false)
        );
    }

    @Transactional(readOnly = true)
    public ApplicationDraftResponse generateAdvocateLeave(Long courtId, ApplicationDraftRequest request) {
        Court court = courtRepository.findById(courtId)
                .orElseThrow(() -> new ResourceNotFoundException("Court not found with id " + courtId));

        LocalDate fromDate = request.getApplicationDate() != null
                ? request.getApplicationDate()
                : LocalDate.now();
        LocalDate toDate = request.getRequestedNextDate() != null
                ? request.getRequestedNextDate()
                : fromDate;

        if (toDate.isBefore(fromDate)) {
            throw new IllegalArgumentException("Leave end date cannot be before start date.");
        }

        boolean hindi = isHindi(request.getLanguage());
        if (hindi) {
            String reason = hasText(request.getReason())
                    ? request.getReason().trim()
                    : "अत्यावश्यक व्यक्तिगत कार्य";

            String period = fromDate.equals(toDate)
                    ? "दिनांक " + fromDate.format(DATE_FORMAT) + " को"
                    : "दिनांक " + fromDate.format(DATE_FORMAT) + " से " + toDate.format(DATE_FORMAT) + " तक";

            List<String> paragraphs = List.of(
                    "1. यह कि अधोहस्ताक्षरी अधिवक्ता " + reason + " के कारण " + period
                            + " माननीय न्यायालय में उपस्थित होने में असमर्थ रहेंगे।",
                    "2. विनम्र निवेदन है कि उक्त अवधि में अधोहस्ताक्षरी के वादों में कोई प्रतिकूल आदेश पारित न किया जाए तथा उपयुक्त अग्रिम तिथि नियत करने की कृपा करें।"
            );

            return new ApplicationDraftResponse(
                    buildCourtHeader(court, true),
                    "अधिवक्ता " + advocateName + " के समस्त सूचीबद्ध वाद",
                    "अवकाश प्रार्थना-पत्र / अनुपस्थिति सूचना (" + period + ")",
                    paragraphs,
                    "दिनांक: " + LocalDate.now().format(DATE_FORMAT),
                    buildSignatureBlock(true)
            );
        }

        String reason = hasText(request.getReason())
                ? request.getReason().trim()
                : "urgent personal work";

        String period = fromDate.equals(toDate)
                ? "on " + fromDate.format(DATE_FORMAT)
                : "from " + fromDate.format(DATE_FORMAT) + " to " + toDate.format(DATE_FORMAT);

        List<String> paragraphs = List.of(
                "1. That the undersigned counsel will be unable to attend this Honourable Court "
                        + period + " due to " + reason + ".",
                "2. It is humbly requested that no adverse order be passed in matters represented by the undersigned during the aforesaid period and suitable next dates may kindly be fixed."
        );

        return new ApplicationDraftResponse(
                buildCourtHeader(court, false),
                "All Listed Matters of " + advocateName,
                "Leave Note / Intimation of Absence (" + period + ")",
                paragraphs,
                "Date: " + LocalDate.now().format(DATE_FORMAT),
                buildSignatureBlock(false)
        );
    }

    private static boolean isHindi(String language) {
        if (!hasText(language)) {
            return true;
        }
        String normalized = language.trim().toLowerCase(Locale.ROOT);
        return normalized.equals("hi") || normalized.equals("hindi");
    }

    private static String buildCourtHeader(Court court, boolean hindi) {
        String room = hasText(court.getRoomOrBench()) ? " (" + court.getRoomOrBench() + ")" : "";
        if (hindi) {
            return "माननीय न्यायालय " + court.getCourtName() + room + ", " + court.getCity();
        }
        return "IN THE COURT OF " + court.getCourtName().toUpperCase(Locale.ROOT)
                + room + ", " + court.getCity().toUpperCase(Locale.ROOT);
    }

    private static String buildCaseTitle(LegalCase legalCase, Client client, boolean hindi) {
        String vs = hindi ? "  बनाम  " : "  Vs.  ";
        String parties = legalCase.getClientSide() == ClientSide.RESPONDENT
                ? legalCase.getOppositeParty() + vs + client.getFullName()
                : client.getFullName() + vs + legalCase.getOppositeParty();
        String label = hindi ? "वाद संख्या " : "Case No. ";
        return label + legalCase.getCaseNumber() + " | " + parties;
    }

    private static String buildSectionsLine(LegalCase legalCase, boolean hindi) {
        if (legalCase.getLegalSections() == null || legalCase.getLegalSections().isEmpty()) {
            return "";
        }
        String joined = legalCase.getLegalSections().stream()
                .map(s -> s.getSectionNumber() + " " + s.getActName())
                .collect(Collectors.joining(", "));
        return hindi ? " (अंतर्गत धारा " + joined + ")" : " (u/s " + joined + ")";
    }

    private String buildSignatureBlock(boolean hindi) {
        String title = hindi ? ", अधिवक्ता" : ", Advocate";
        String enrollmentLabel = hindi ? "\nपंजीयन संख्या: " : "\nEnrollment No.: ";
        StringBuilder sb = new StringBuilder(advocateName).append(title);
        if (hasText(enrollmentNo)) {
            sb.append(enrollmentLabel).append(enrollmentNo);
        }
        if (hasText(chamberAddress)) {
            sb.append("\n").append(chamberAddress);
        }
        return sb.toString();
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
