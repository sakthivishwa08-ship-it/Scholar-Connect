package com.scholarconnect.recommendation;

import com.scholarconnect.common.ResourceNotFoundException;
import com.scholarconnect.common.UrlValidationService;
import com.scholarconnect.notification.EmailService;
import com.scholarconnect.scholarship.LiveStatus;
import com.scholarconnect.scholarship.Scholarship;
import com.scholarconnect.scholarship.ScholarshipRepository;
import com.scholarconnect.scholarship.ScholarshipService;
import com.scholarconnect.user.StudentProfile;
import com.scholarconnect.user.StudentProfileRepository;
import com.scholarconnect.user.User;
import com.scholarconnect.user.UserRepository;
import org.springframework.core.io.Resource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationDocumentRepository documentRepository;
    private final ApplicationStatusHistoryRepository historyRepository;
    private final ScholarshipRepository scholarshipRepository;
    private final StudentProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final RecommendationService recommendationService;
    private final DocumentStorageService storageService;
    private final UrlValidationService urlValidationService;
    private final EmailService emailService;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            ApplicationDocumentRepository documentRepository,
            ApplicationStatusHistoryRepository historyRepository,
            ScholarshipRepository scholarshipRepository,
            StudentProfileRepository profileRepository,
            UserRepository userRepository,
            RecommendationService recommendationService,
            DocumentStorageService storageService,
            UrlValidationService urlValidationService,
            EmailService emailService) {
        this.applicationRepository = applicationRepository;
        this.documentRepository = documentRepository;
        this.historyRepository = historyRepository;
        this.scholarshipRepository = scholarshipRepository;
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
        this.recommendationService = recommendationService;
        this.storageService = storageService;
        this.urlValidationService = urlValidationService;
        this.emailService = emailService;
    }

    @Transactional
    public ApplicationDetailView createOrGetDraft(Long userId, Long scholarshipId) {
        Scholarship s = scholarshipRepository.findById(scholarshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Scholarship not found"));
        if (!s.isActive() || !s.isPublished() || s.isArchived()) {
            throw new IllegalArgumentException("This scholarship is not currently open for applications.");
        }
        if (s.getLiveStatus() == LiveStatus.EXPIRED || s.getLiveStatus() == LiveStatus.CLOSED
                || (s.getApplicationDeadline() != null && s.getApplicationDeadline().isBefore(LocalDate.now()))) {
            throw new IllegalArgumentException("The application deadline for this scholarship has passed.");
        }

        Optional<Application> existingOpt = applicationRepository.findByUserIdAndScholarshipId(userId, scholarshipId);
        if (existingOpt.isPresent()) {
            Application existing = existingOpt.get();
            if (!"DRAFT".equalsIgnoreCase(existing.getStatus()) && !"WITHDRAWN".equalsIgnoreCase(existing.getStatus())) {
                return toDetailView(existing);
            }
            if ("WITHDRAWN".equalsIgnoreCase(existing.getStatus())) {
                existing.setStatus("DRAFT");
                existing.setCurrentStep(1);
                applicationRepository.save(existing);
            }
            return toDetailView(existing);
        }

        Application draft = new Application();
        draft.setUserId(userId);
        draft.setScholarshipId(scholarshipId);
        draft.setApplicationCode("SC-" + LocalDate.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        draft.setStatus("DRAFT");
        draft.setCurrentStep(1);
        draft.setDocVerificationStatus("PENDING");
        draft = applicationRepository.save(draft);
        return toDetailView(draft);
    }

    @Transactional
    public ApplicationDocumentView uploadDocument(Long applicationId, Long currentUserId, boolean isAdmin, String documentType, MultipartFile file) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        if (!isAdmin && !app.getUserId().equals(currentUserId)) {
            throw new AccessDeniedException("You cannot upload documents to another student's application.");
        }
        if (documentType == null || documentType.isBlank()) {
            throw new IllegalArgumentException("Document type is required.");
        }
        String normType = documentType.trim().toUpperCase(Locale.ROOT);
        DocumentStorageService.StoredFileResult stored = storageService.store(applicationId, normType, file);

        ApplicationDocument doc = documentRepository.findByApplicationIdAndDocumentType(applicationId, normType)
                .orElseGet(ApplicationDocument::new);
        if (doc.getStoredPath() != null) {
            storageService.deleteIfExists(doc.getStoredPath());
        }
        doc.setApplicationId(applicationId);
        doc.setDocumentType(normType);
        doc.setOriginalFilename(stored.originalFilename());
        doc.setContentType(stored.contentType());
        doc.setFileSize(stored.fileSize());
        doc.setStoredPath(stored.storedPath());
        doc.setVerificationStatus("UPLOADED");
        doc.setReviewerRemark(null);
        doc.setUploadedAt(Instant.now());
        doc = documentRepository.save(doc);

        if ("ADDITIONAL_DOCUMENTS_REQUIRED".equalsIgnoreCase(app.getStatus())) {
            String prev = app.getStatus();
            app.setStatus("DOCUMENT_VERIFICATION");
            app.setDocVerificationStatus("IN_PROGRESS");
            app.setCurrentStep(3);
            applicationRepository.save(app);
            recordHistory(app.getId(), prev, "DOCUMENT_VERIFICATION", "Student uploaded requested document: " + normType, currentUserId);
        }

        return toDocView(doc);
    }

    @Transactional
    public void deleteDocument(Long applicationId, Long docId, Long currentUserId) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        if (!app.getUserId().equals(currentUserId)) {
            throw new AccessDeniedException("You cannot modify another student's documents.");
        }
        if (!"DRAFT".equalsIgnoreCase(app.getStatus()) && !"ADDITIONAL_DOCUMENTS_REQUIRED".equalsIgnoreCase(app.getStatus())) {
            throw new IllegalArgumentException("Documents cannot be deleted after final submission.");
        }
        ApplicationDocument doc = documentRepository.findById(docId)
                .filter(d -> d.getApplicationId().equals(applicationId))
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
        storageService.deleteIfExists(doc.getStoredPath());
        documentRepository.delete(doc);
    }

    @Transactional
    public ApplicationDetailView submitApplication(Long applicationId, Long userId, String notes) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        if (!app.getUserId().equals(userId)) {
            throw new AccessDeniedException("You cannot submit another student's application.");
        }
        if (!"DRAFT".equalsIgnoreCase(app.getStatus())) {
            throw new IllegalArgumentException("This application has already been submitted.");
        }

        Scholarship scholarship = scholarshipRepository.findById(app.getScholarshipId())
                .orElseThrow(() -> new ResourceNotFoundException("Scholarship not found"));
        if (!scholarship.isActive() || !scholarship.isPublished() || scholarship.isArchived()) {
            throw new IllegalArgumentException("This scholarship is no longer accepting applications.");
        }
        if (scholarship.getLiveStatus() == LiveStatus.EXPIRED || scholarship.getLiveStatus() == LiveStatus.CLOSED
                || (scholarship.getApplicationDeadline() != null && scholarship.getApplicationDeadline().isBefore(LocalDate.now()))) {
            throw new IllegalArgumentException("Cannot submit after the application deadline.");
        }

        StudentProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Please complete your student profile before applying."));
        RecommendationService.RecommendedScholarshipItem eval = recommendationService.evaluateSingle(profile, scholarship, userId, "en");
        if (eval.eligibilityStatus() != RecommendationService.EligibilityStatus.ELIGIBLE) {
            String reason = !eval.failedReasons().isEmpty()
                    ? String.join("; ", eval.failedReasons())
                    : String.join("; ", eval.unverifiedChecks());
            throw new IllegalArgumentException("You do not meet all eligibility requirements for this scholarship: " + reason);
        }

        List<String> requiredDocs = ScholarshipService.parseRequiredDocuments(scholarship);
        Set<String> uploadedTypes = documentRepository.findByApplicationIdOrderByUploadedAtAsc(applicationId).stream()
                .map(ApplicationDocument::getDocumentType)
                .collect(java.util.stream.Collectors.toSet());
        List<String> missingDocs = requiredDocs.stream().filter(req -> !uploadedTypes.contains(req)).toList();
        if (!missingDocs.isEmpty()) {
            throw new IllegalArgumentException("Please upload all required documents before submitting: " + String.join(", ", missingDocs));
        }

        app.setNotes(urlValidationService.sanitizePlainText(notes));
        app.setStatus("SUBMITTED");
        app.setCurrentStep(1);
        app.setDocVerificationStatus("PENDING");
        app = applicationRepository.save(app);

        recordHistory(app.getId(), "DRAFT", "SUBMITTED", "Application submitted with " + uploadedTypes.size() + " document(s).", userId);

        User student = userRepository.findById(userId).orElse(null);
        if (student != null) {
            safeSendStatusEmail(student, scholarship, "SUBMITTED", app.getApplicationCode(), null);
        }
        return toDetailView(app);
    }

    @Transactional
    public ApplicationDetailView withdrawApplication(Long applicationId, Long userId) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        if (!app.getUserId().equals(userId)) {
            throw new AccessDeniedException("Unauthorized access to application.");
        }
        if ("APPROVED".equalsIgnoreCase(app.getStatus()) || "REJECTED".equalsIgnoreCase(app.getStatus())) {
            throw new IllegalArgumentException("Cannot withdraw a finalized application.");
        }
        String prev = app.getStatus();
        app.setStatus("WITHDRAWN");
        app = applicationRepository.save(app);
        recordHistory(app.getId(), prev, "WITHDRAWN", "Withdrawn by student.", userId);
        return toDetailView(app);
    }

    public List<ApplicationDetailView> listForStudent(Long userId) {
        return applicationRepository.findByUserIdOrderBySubmittedAtDesc(userId).stream()
                .filter(a -> !"DRAFT".equalsIgnoreCase(a.getStatus()))
                .map(this::toDetailView)
                .toList();
    }

    public ApplicationDetailView getForStudentOrAdmin(Long applicationId, Long currentUserId, boolean isAdmin) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        if (!isAdmin && !app.getUserId().equals(currentUserId)) {
            throw new AccessDeniedException("Access denied to this application.");
        }
        return toDetailView(app);
    }

    public List<ApplicationDocumentView> listDocuments(Long applicationId, Long currentUserId, boolean isAdmin) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        if (!isAdmin && !app.getUserId().equals(currentUserId)) {
            throw new AccessDeniedException("Access denied to these documents.");
        }
        return documentRepository.findByApplicationIdOrderByUploadedAtAsc(applicationId).stream()
                .map(this::toDocView)
                .toList();
    }

    public DocumentDownloadPayload loadDocumentFile(Long docId, Long currentUserId, boolean isAdmin) {
        ApplicationDocument doc = documentRepository.findById(docId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
        Application app = applicationRepository.findById(doc.getApplicationId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        if (!isAdmin && !app.getUserId().equals(currentUserId)) {
            throw new AccessDeniedException("Access denied to this document.");
        }
        Resource resource = storageService.loadAsResource(doc.getStoredPath());
        return new DocumentDownloadPayload(doc.getOriginalFilename(), doc.getContentType(), resource);
    }

    @Transactional
    public ApplicationDetailView updateStatusByAdmin(Long applicationId, Long adminUserId, String newStatus, String remarks, String rejectionReason) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        String normalized = newStatus == null ? "UNDER_REVIEW" : newStatus.trim().toUpperCase(Locale.ROOT);
        if ("REJECTED".equals(normalized) && (rejectionReason == null || rejectionReason.isBlank())) {
            throw new IllegalArgumentException("A rejection reason is required when rejecting an application.");
        }

        String prev = app.getStatus();
        if (("APPROVED".equalsIgnoreCase(prev) || "REJECTED".equalsIgnoreCase(prev) || "WITHDRAWN".equalsIgnoreCase(prev))
                && !prev.equalsIgnoreCase(normalized)) {
            throw new IllegalArgumentException("Finalized application status (" + prev + ") cannot be transitioned to " + normalized + ".");
        }
        if ("DRAFT".equalsIgnoreCase(prev)) {
            throw new IllegalArgumentException("Draft application has not been submitted by the student yet.");
        }
        app.setStatus(normalized);
        app.setCurrentStep(stepForStatus(normalized));
        if (remarks != null && !remarks.isBlank()) {
            app.setAdminRemarks(urlValidationService.sanitizePlainText(remarks));
        }
        if ("REJECTED".equals(normalized)) {
            app.setRejectionReason(urlValidationService.sanitizePlainText(rejectionReason));
        }
        if ("DOCUMENT_VERIFICATION".equals(normalized)) {
            app.setDocVerificationStatus("IN_PROGRESS");
        } else if ("APPROVED".equals(normalized)) {
            app.setDocVerificationStatus("VERIFIED");
        }
        app.setReviewedByUserId(adminUserId);
        app.setReviewedAt(Instant.now());
        app = applicationRepository.save(app);

        String historyMsg = "REJECTED".equals(normalized) ? rejectionReason : remarks;
        recordHistory(app.getId(), prev, normalized, historyMsg, adminUserId);

        User student = userRepository.findById(app.getUserId()).orElse(null);
        Scholarship scholarship = scholarshipRepository.findById(app.getScholarshipId()).orElse(null);
        if (student != null && scholarship != null) {
            safeSendStatusEmail(student, scholarship, normalized, app.getApplicationCode(), historyMsg);
        }
        return toDetailView(app);
    }

    @Transactional
    public ApplicationDocumentView verifyDocumentByAdmin(Long applicationId, Long docId, Long adminUserId, String status, String remark) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        ApplicationDocument doc = documentRepository.findById(docId)
                .filter(d -> d.getApplicationId().equals(applicationId))
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
        String normStatus = "VERIFIED".equalsIgnoreCase(status) ? "VERIFIED" : "REJECTED";
        doc.setVerificationStatus(normStatus);
        doc.setReviewerRemark(urlValidationService.sanitizePlainText(remark));
        doc.setVerifiedByUserId(adminUserId);
        doc.setVerifiedAt(Instant.now());
        doc = documentRepository.save(doc);

        List<ApplicationDocument> allDocs = documentRepository.findByApplicationIdOrderByUploadedAtAsc(applicationId);
        boolean allVerified = !allDocs.isEmpty() && allDocs.stream().allMatch(d -> "VERIFIED".equals(d.getVerificationStatus()));
        boolean anyRejected = allDocs.stream().anyMatch(d -> "REJECTED".equals(d.getVerificationStatus()));
        app.setDocVerificationStatus(allVerified ? "VERIFIED" : (anyRejected ? "REJECTED" : "IN_PROGRESS"));
        applicationRepository.save(app);

        return toDocView(doc);
    }

    @Transactional
    public ApplicationDetailView requestAdditionalDocuments(Long applicationId, Long adminUserId, String requestedDocumentTypes, String remarks) {
        if (remarks == null || remarks.isBlank()) {
            throw new IllegalArgumentException("Please provide a message explaining which documents are required.");
        }
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        String prev = app.getStatus();
        app.setStatus("ADDITIONAL_DOCUMENTS_REQUIRED");
        app.setCurrentStep(3);
        app.setDocVerificationStatus("ADDITIONAL_REQUIRED");
        app.setRequestedDocumentTypes(urlValidationService.sanitizePlainText(requestedDocumentTypes));
        app.setAdminRemarks(urlValidationService.sanitizePlainText(remarks));
        app.setReviewedByUserId(adminUserId);
        app.setReviewedAt(Instant.now());
        app = applicationRepository.save(app);

        recordHistory(app.getId(), prev, "ADDITIONAL_DOCUMENTS_REQUIRED",
                "Requested: " + (requestedDocumentTypes != null ? requestedDocumentTypes : "Document") + " — " + remarks,
                adminUserId);

        User student = userRepository.findById(app.getUserId()).orElse(null);
        Scholarship scholarship = scholarshipRepository.findById(app.getScholarshipId()).orElse(null);
        if (student != null && scholarship != null) {
            safeSendStatusEmail(student, scholarship, "ADDITIONAL_DOCUMENTS_REQUIRED", app.getApplicationCode(), remarks);
        }
        return toDetailView(app);
    }

    public List<ApplicationDetailView> listAllForAdmin(String statusFilter) {
        return applicationRepository.findAll().stream()
                .filter(a -> !"DRAFT".equalsIgnoreCase(a.getStatus()))
                .filter(a -> statusFilter == null || statusFilter.isBlank() || "ALL".equalsIgnoreCase(statusFilter)
                        || a.getStatus().equalsIgnoreCase(statusFilter))
                .sorted(Comparator.comparing(Application::getSubmittedAt).reversed())
                .map(this::toDetailView)
                .toList();
    }

    private void recordHistory(Long appId, String from, String to, String remarks, Long userId) {
        ApplicationStatusHistory h = new ApplicationStatusHistory();
        h.setApplicationId(appId);
        h.setFromStatus(from);
        h.setToStatus(to);
        h.setRemarks(remarks);
        h.setChangedByUserId(userId);
        historyRepository.save(h);
    }

    private void safeSendStatusEmail(User student, Scholarship scholarship, String status, String code, String remarks) {
        try {
            emailService.sendApplicationStatusUpdate(student, scholarship, status, code, remarks);
        } catch (Exception ignored) {
            // Email failure must never roll back or lose application status updates
        }
    }

    private int stepForStatus(String status) {
        return switch (status) {
            case "SUBMITTED" -> 1;
            case "UNDER_REVIEW" -> 2;
            case "DOCUMENT_VERIFICATION", "ADDITIONAL_DOCUMENTS_REQUIRED" -> 3;
            case "APPROVED", "REJECTED", "WITHDRAWN" -> 4;
            default -> 1;
        };
    }

    private ApplicationDetailView toDetailView(Application a) {
        Scholarship s = scholarshipRepository.findById(a.getScholarshipId()).orElse(null);
        User student = userRepository.findById(a.getUserId()).orElse(null);
        StudentProfile profile = profileRepository.findByUserId(a.getUserId()).orElse(null);
        List<ApplicationDocumentView> docs = documentRepository.findByApplicationIdOrderByUploadedAtAsc(a.getId()).stream()
                .map(this::toDocView).toList();
        List<StatusHistoryView> history = historyRepository.findByApplicationIdOrderByChangedAtAsc(a.getId()).stream()
                .map(h -> new StatusHistoryView(h.getId(), h.getFromStatus(), h.getToStatus(), h.getRemarks(), h.getChangedAt()))
                .toList();

        RecommendationService.RecommendedScholarshipItem eligibility = (s != null && profile != null)
                ? recommendationService.evaluateSingle(profile, s, a.getUserId(), "en")
                : null;

        return new ApplicationDetailView(
                a.getId(),
                a.getApplicationCode(),
                a.getScholarshipId(),
                s != null ? s.getTitle() : "Scholarship",
                s != null ? s.getProviderName() : "",
                s != null ? s.getAmountDisplay() : "",
                s != null && s.getApplicationDeadline() != null ? s.getApplicationDeadline().toString() : "TBD",
                s != null ? ScholarshipService.parseRequiredDocuments(s) : List.of(),
                a.getUserId(),
                student != null ? student.getFullName() : "Student",
                student != null ? student.getEmail() : "",
                a.getStatus(),
                a.getCurrentStep(),
                a.getDocVerificationStatus(),
                a.getNotes(),
                a.getAdminRemarks(),
                a.getRejectionReason(),
                a.getRequestedDocumentTypes(),
                a.getSubmittedAt(),
                a.getUpdatedAt(),
                a.getReviewedAt(),
                docs,
                history,
                eligibility
        );
    }

    private ApplicationDocumentView toDocView(ApplicationDocument d) {
        return new ApplicationDocumentView(
                d.getId(),
                d.getDocumentType(),
                d.getOriginalFilename(),
                d.getContentType(),
                d.getFileSize(),
                d.getVerificationStatus(),
                d.getReviewerRemark(),
                d.getUploadedAt()
        );
    }

    public record DocumentDownloadPayload(String filename, String contentType, Resource resource) {}

    public record ApplicationDocumentView(
            Long id,
            String documentType,
            String originalFilename,
            String contentType,
            long fileSize,
            String verificationStatus,
            String reviewerRemark,
            Instant uploadedAt
    ) {}

    public record StatusHistoryView(
            Long id,
            String fromStatus,
            String toStatus,
            String remarks,
            Instant changedAt
    ) {}

    public record ApplicationDetailView(
            Long id,
            String applicationCode,
            Long scholarshipId,
            String scholarshipTitle,
            String providerName,
            String amountDisplay,
            String deadline,
            List<String> requiredDocuments,
            Long studentId,
            String studentName,
            String studentEmail,
            String status,
            int currentStep,
            String docVerificationStatus,
            String notes,
            String adminRemarks,
            String rejectionReason,
            String requestedDocumentTypes,
            Instant submittedAt,
            Instant updatedAt,
            Instant reviewedAt,
            List<ApplicationDocumentView> documents,
            List<StatusHistoryView> statusHistory,
            RecommendationService.RecommendedScholarshipItem eligibilityEvaluation
    ) {}
}
