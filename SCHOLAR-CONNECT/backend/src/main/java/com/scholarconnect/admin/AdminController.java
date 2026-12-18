package com.scholarconnect.admin;

import com.scholarconnect.common.ResourceNotFoundException;
import com.scholarconnect.discovery.ScholarshipVerificationRepository;
import com.scholarconnect.discovery.VerificationStatus;
import com.scholarconnect.feedback.StudentFeedbackRepository;
import com.scholarconnect.notification.EmailNotification;
import com.scholarconnect.notification.EmailNotificationRepository;
import com.scholarconnect.notification.EmailService;
import com.scholarconnect.recommendation.Application;
import com.scholarconnect.recommendation.ApplicationRepository;
import com.scholarconnect.recommendation.ApplicationService;
import com.scholarconnect.recommendation.EligibilityCriterion;
import com.scholarconnect.recommendation.EligibilityCriterionRepository;
import com.scholarconnect.scholarship.Scholarship;
import com.scholarconnect.scholarship.ScholarshipDtos;
import com.scholarconnect.scholarship.ScholarshipRepository;
import com.scholarconnect.scholarship.ScholarshipService;
import com.scholarconnect.scholarship.ScholarshipTranslation;
import com.scholarconnect.user.StudentProfile;
import com.scholarconnect.user.StudentProfileRepository;
import com.scholarconnect.user.User;
import com.scholarconnect.user.UserRepository;
import com.scholarconnect.user.UserRole;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final StudentProfileRepository profileRepository;
    private final ScholarshipRepository scholarshipRepository;
    private final ScholarshipService scholarshipService;
    private final ScholarshipVerificationRepository verificationRepository;
    private final ApplicationRepository applicationRepository;
    private final ApplicationService applicationService;
    private final EligibilityCriterionRepository criterionRepository;
    private final EmailNotificationRepository emailNotificationRepository;
    private final StudentFeedbackRepository feedbackRepository;
    private final EmailService emailService;

    public AdminController(
            UserRepository userRepository,
            StudentProfileRepository profileRepository,
            ScholarshipRepository scholarshipRepository,
            ScholarshipService scholarshipService,
            ScholarshipVerificationRepository verificationRepository,
            ApplicationRepository applicationRepository,
            ApplicationService applicationService,
            EligibilityCriterionRepository criterionRepository,
            EmailNotificationRepository emailNotificationRepository,
            StudentFeedbackRepository feedbackRepository,
            EmailService emailService) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.scholarshipRepository = scholarshipRepository;
        this.scholarshipService = scholarshipService;
        this.verificationRepository = verificationRepository;
        this.applicationRepository = applicationRepository;
        this.applicationService = applicationService;
        this.criterionRepository = criterionRepository;
        this.emailNotificationRepository = emailNotificationRepository;
        this.feedbackRepository = feedbackRepository;
        this.emailService = emailService;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        long students = userRepository.countByRole(UserRole.STUDENT);
        long scholarships = scholarshipRepository.count();
        long publishedScholarships = scholarshipRepository.countByPublishedTrueAndActiveTrueAndArchivedFalse();
        long pendingVerifications = verificationRepository.findByVerificationStatus(VerificationStatus.PENDING).size();
        List<Application> allApps = applicationRepository.findAll().stream()
                .filter(a -> !"DRAFT".equalsIgnoreCase(a.getStatus()))
                .toList();
        long totalApplications = allApps.size();
        long submitted = allApps.stream().filter(a -> "SUBMITTED".equalsIgnoreCase(a.getStatus())).count();
        long underReview = allApps.stream().filter(a -> "UNDER_REVIEW".equalsIgnoreCase(a.getStatus()) || "UNDER REVIEW".equalsIgnoreCase(a.getStatus()) || "DOCUMENT_VERIFICATION".equalsIgnoreCase(a.getStatus()) || "ADDITIONAL_DOCUMENTS_REQUIRED".equalsIgnoreCase(a.getStatus())).count();
        long approved = allApps.stream().filter(a -> "APPROVED".equalsIgnoreCase(a.getStatus())).count();
        long rejected = allApps.stream().filter(a -> "REJECTED".equalsIgnoreCase(a.getStatus())).count();
        long awaitingReview = submitted + underReview;
        long feedbackCount = feedbackRepository.count();

        Map<String, Long> monthCounts = new java.util.LinkedHashMap<>();
        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("MMM").withZone(java.time.ZoneId.systemDefault());
        for (Application a : allApps) {
            String m = fmt.format(a.getSubmittedAt());
            monthCounts.put(m, monthCounts.getOrDefault(m, 0L) + 1);
        }
        List<Map<String, Object>> monthlySeries = monthCounts.entrySet().stream()
                .map(e -> Map.<String, Object>of("m", e.getKey(), "v", e.getValue()))
                .toList();

        return Map.ofEntries(
                Map.entry("registeredStudents", students),
                Map.entry("totalScholarships", scholarships),
                Map.entry("publishedScholarships", publishedScholarships),
                Map.entry("pendingVerifications", pendingVerifications),
                Map.entry("totalApplications", totalApplications),
                Map.entry("pendingApplications", awaitingReview),
                Map.entry("applicationsAwaitingReview", awaitingReview),
                Map.entry("applicationsApproved", approved),
                Map.entry("applicationsRejected", rejected),
                Map.entry("feedbackCount", feedbackCount),
                Map.entry("statusBreakdown", Map.of(
                        "submitted", submitted,
                        "underReview", underReview,
                        "approved", approved,
                        "rejected", rejected
                )),
                Map.entry("monthlyApplications", monthlySeries)
        );
    }

    @GetMapping("/settings")
    public Map<String, Object> getSettings(@AuthenticationPrincipal UserDetails principal) {
        User admin = userRepository.findByEmailIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return Map.of(
                "fullName", admin.getFullName(),
                "email", admin.getEmail(),
                "preferredLanguage", admin.getPreferredLanguage()
        );
    }

    @PutMapping("/settings")
    public Map<String, Object> updateSettings(
            @AuthenticationPrincipal UserDetails principal,
            @RequestBody Map<String, String> body) {
        User admin = userRepository.findByEmailIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (body.containsKey("fullName") && !body.get("fullName").isBlank()) {
            admin.setFullName(body.get("fullName").trim());
        }
        if (body.containsKey("preferredLanguage") && !body.get("preferredLanguage").isBlank()) {
            admin.setPreferredLanguage(com.scholarconnect.common.SupportedLanguage.normalize(body.get("preferredLanguage")));
        }
        userRepository.save(admin);
        return Map.of(
                "fullName", admin.getFullName(),
                "email", admin.getEmail(),
                "preferredLanguage", admin.getPreferredLanguage()
        );
    }

    @GetMapping("/students")
    public List<AdminStudentRow> listStudents() {
        return userRepository.findByRole(UserRole.STUDENT).stream()
                .map(u -> {
                    StudentProfile p = profileRepository.findByUserId(u.getId()).orElse(null);
                    long appCount = applicationRepository.findByUserIdOrderBySubmittedAtDesc(u.getId()).stream()
                            .filter(a -> !"DRAFT".equalsIgnoreCase(a.getStatus()))
                            .count();
                    return new AdminStudentRow(
                            u.getId(),
                            u.getFullName(),
                            u.getEmail(),
                            p != null && p.getCourseName() != null ? p.getCourseName() : "Not set",
                            p != null && p.getState() != null ? p.getState() : "Not set",
                            u.isActive() ? (u.isEmailVerified() ? "Active (Verified)" : "Active (Unverified)") : "Deactivated",
                            u.isActive(),
                            appCount,
                            u.getPreferredLanguage()
                    );
                })
                .toList();
    }

    @GetMapping("/students/{id}")
    public Map<String, Object> getStudentDetails(@PathVariable Long id) {
        User u = userRepository.findById(id)
                .filter(user -> user.getRole() == UserRole.STUDENT)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        StudentProfile p = profileRepository.findByUserId(u.getId()).orElse(null);
        List<ApplicationService.ApplicationDetailView> apps = applicationService.listForStudent(u.getId());
        return Map.of(
                "id", u.getId(),
                "fullName", u.getFullName(),
                "email", u.getEmail(),
                "active", u.isActive(),
                "emailVerified", u.isEmailVerified(),
                "preferredLanguage", u.getPreferredLanguage(),
                "profile", p != null ? profileToSafeMap(p) : Map.of(),
                "applications", apps
        );
    }

    @PatchMapping("/students/{id}/toggle-active")
    public Map<String, Object> toggleStudentActive(@PathVariable Long id) {
        User u = userRepository.findById(id)
                .filter(user -> user.getRole() == UserRole.STUDENT)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        u.setActive(!u.isActive());
        userRepository.save(u);
        return Map.of("id", u.getId(), "active", u.isActive());
    }

    @GetMapping("/email-status")
    public Map<String, Object> emailStatus() {
        boolean enabled = emailService.isMailEnabled();
        return Map.of(
                "mailEnabled", enabled,
                "message", enabled
                        ? "SMTP email delivery is enabled."
                        : "SMTP email delivery is disabled (MAIL_ENABLED=false). Emails are recorded as SKIPPED until SMTP environment variables are configured."
        );
    }

    @GetMapping("/scholarships")
    public List<ScholarshipDtos.ScholarshipView> listAllScholarships(@RequestParam(defaultValue = "en") String lang) {
        return scholarshipService.listAllForAdmin(lang);
    }

    @PostMapping("/scholarships")
    public ScholarshipDtos.ScholarshipView createScholarship(
            @Valid @RequestBody ScholarshipDtos.ScholarshipUpsertRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        Long adminId = resolveAdminId(principal);
        return scholarshipService.create(request, adminId);
    }

    @PutMapping("/scholarships/{id}")
    public ScholarshipDtos.ScholarshipView updateScholarship(
            @PathVariable Long id,
            @Valid @RequestBody ScholarshipDtos.ScholarshipUpsertRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        Long adminId = resolveAdminId(principal);
        return scholarshipService.update(id, request, adminId);
    }

    @DeleteMapping("/scholarships/{id}")
    public Map<String, Object> deleteScholarship(@PathVariable Long id) {
        scholarshipService.delete(id);
        return Map.of("deleted", true, "id", id);
    }

    @GetMapping("/scholarships/{id}/translations")
    public List<ScholarshipTranslation> listTranslations(@PathVariable Long id) {
        return scholarshipService.listTranslations(id);
    }

    @PostMapping("/scholarships/{id}/translations")
    public ScholarshipTranslation upsertTranslation(
            @PathVariable Long id,
            @Valid @RequestBody ScholarshipDtos.TranslationRequest request) {
        return scholarshipService.upsertTranslation(id, request);
    }

    @GetMapping("/applications")
    public List<ApplicationService.ApplicationDetailView> listApplications(@RequestParam(required = false) String status) {
        return applicationService.listAllForAdmin(status);
    }

    @GetMapping("/applications/{id}")
    public Map<String, Object> getApplicationForReview(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails principal) {
        Long adminId = resolveAdminId(principal);
        ApplicationService.ApplicationDetailView detail = applicationService.getForStudentOrAdmin(id, adminId, true);
        StudentProfile profile = profileRepository.findByUserId(detail.studentId()).orElse(null);
        return Map.of(
                "application", detail,
                "studentProfile", profile != null ? profileToSafeMap(profile) : Map.of()
        );
    }

    @PutMapping("/applications/{id}/status")
    public ApplicationService.ApplicationDetailView updateApplicationStatus(
            @PathVariable Long id,
            @RequestBody AdminStatusUpdateRequest body,
            @AuthenticationPrincipal UserDetails principal) {
        return applicationService.updateStatusByAdmin(
                id,
                resolveAdminId(principal),
                body.status(),
                body.remarks(),
                body.rejectionReason()
        );
    }

    @PutMapping("/applications/{id}/documents/{documentId}/verify")
    public ApplicationService.ApplicationDocumentView verifyDocument(
            @PathVariable Long id,
            @PathVariable Long documentId,
            @RequestBody DocumentVerifyRequest body,
            @AuthenticationPrincipal UserDetails principal) {
        return applicationService.verifyDocumentByAdmin(
                id,
                documentId,
                resolveAdminId(principal),
                body.status(),
                body.remark()
        );
    }

    @PostMapping("/applications/{id}/request-documents")
    public ApplicationService.ApplicationDetailView requestAdditionalDocuments(
            @PathVariable Long id,
            @RequestBody RequestDocumentsBody body,
            @AuthenticationPrincipal UserDetails principal) {
        return applicationService.requestAdditionalDocuments(
                id,
                resolveAdminId(principal),
                body.requestedDocumentTypes(),
                body.remarks()
        );
    }

    private Map<String, Object> profileToSafeMap(StudentProfile p) {
        Map<String, Object> map = new java.util.LinkedHashMap<>();
        map.put("studentName", p.getStudentName());
        map.put("dob", p.getDob() != null ? p.getDob().toString() : "");
        map.put("gender", p.getGender());
        map.put("community", p.getCommunity());
        map.put("minorityStatus", p.isMinorityStatus());
        map.put("firstGraduate", p.isFirstGraduate());
        map.put("mobileNumber", p.getMobileNumber());
        map.put("state", p.getState());
        map.put("district", p.getDistrict());
        map.put("ruralArea", p.isRuralArea());
        map.put("collegeName", p.getCollegeName());
        map.put("institutionType", p.getInstitutionType());
        map.put("educationLevel", p.getEducationLevel());
        map.put("courseName", p.getCourseName());
        map.put("currentYear", p.getCurrentYear());
        map.put("gradingSystem", p.getGradingSystem());
        map.put("percentage", p.getPercentage());
        map.put("cgpa", p.getCgpa());
        map.put("annualIncome", p.getAnnualIncome());
        map.put("aadhaarMasked", p.getAadhaarLast4() != null ? "XXXX-XXXX-" + p.getAadhaarLast4() : "Not entered");
        return map;
    }

    public record AdminStatusUpdateRequest(String status, String remarks, String rejectionReason) {}
    public record DocumentVerifyRequest(String status, String remark) {}
    public record RequestDocumentsBody(String requestedDocumentTypes, String remarks) {}

    @GetMapping("/criteria")
    public List<EligibilityCriterion> getCriteria() {
        return criterionRepository.findAll();
    }

    @PutMapping("/criteria")
    public EligibilityCriterion saveCriteria(@RequestBody CriterionRequest req) {
        EligibilityCriterion c = criterionRepository.findAll().stream().findFirst().orElseGet(EligibilityCriterion::new);
        c.setName(req.name() != null ? req.name() : "Default Criteria");
        c.setMinPercentage(req.minPercentage() != null ? req.minPercentage() : BigDecimal.valueOf(60));
        c.setMaxFamilyIncome(req.maxFamilyIncome() != null ? req.maxFamilyIncome() : BigDecimal.valueOf(300000));
        c.setEligibleCommunities(req.eligibleCommunities() != null ? req.eligibleCommunities() : "All");
        c.setEligibleCourses(req.eligibleCourses() != null ? req.eligibleCourses() : "All");
        c.setEligibleStudyYears(req.eligibleStudyYears() != null ? req.eligibleStudyYears() : "1st to 4th year");
        c.setMinAge(req.minAge() > 0 ? req.minAge() : 17);
        return criterionRepository.save(c);
    }

    @GetMapping("/email-logs")
    public List<EmailNotification> listEmailLogs() {
        return emailNotificationRepository.findTop50ByOrderByCreatedAtDesc();
    }

    private Long resolveAdminId(UserDetails principal) {
        if (principal == null) return null;
        return userRepository.findByEmailIgnoreCase(principal.getUsername()).map(User::getId).orElse(null);
    }

    public record AdminStudentRow(Long id, String name, String email, String course, String state, String status, boolean active, long applicationCount, String preferredLanguage) {}
    public record AdminApplicationRow(Long id, String applicationCode, String scholarshipTitle, String studentName, String submittedAt, String status) {}
    public record CriterionRequest(String name, BigDecimal minPercentage, BigDecimal maxFamilyIncome, String eligibleCommunities, String eligibleCourses, String eligibleStudyYears, int minAge) {}
}
