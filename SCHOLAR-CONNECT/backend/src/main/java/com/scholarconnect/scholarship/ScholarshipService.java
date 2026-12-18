package com.scholarconnect.scholarship;

import com.scholarconnect.common.ResourceNotFoundException;
import com.scholarconnect.common.SupportedLanguage;
import com.scholarconnect.common.UrlValidationService;
import com.scholarconnect.discovery.ScholarshipVerification;
import com.scholarconnect.discovery.ScholarshipVerificationRepository;
import com.scholarconnect.discovery.VerificationStatus;
import com.scholarconnect.notification.EmailService;
import com.scholarconnect.user.User;
import com.scholarconnect.user.UserRepository;
import com.scholarconnect.user.UserRole;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ScholarshipService {

    private final ScholarshipRepository scholarshipRepository;
    private final ScholarshipTranslationRepository translationRepository;
    private final ScholarshipFavouriteRepository favouriteRepository;
    private final ScholarshipVerificationRepository verificationRepository;
    private final UserRepository userRepository;
    private final UrlValidationService urlValidationService;
    private final ScholarshipStatusCalculator statusCalculator;
    private final EmailService emailService;

    public ScholarshipService(
            ScholarshipRepository scholarshipRepository,
            ScholarshipTranslationRepository translationRepository,
            ScholarshipFavouriteRepository favouriteRepository,
            ScholarshipVerificationRepository verificationRepository,
            UserRepository userRepository,
            UrlValidationService urlValidationService,
            ScholarshipStatusCalculator statusCalculator,
            EmailService emailService) {
        this.scholarshipRepository = scholarshipRepository;
        this.translationRepository = translationRepository;
        this.favouriteRepository = favouriteRepository;
        this.verificationRepository = verificationRepository;
        this.userRepository = userRepository;
        this.urlValidationService = urlValidationService;
        this.statusCalculator = statusCalculator;
        this.emailService = emailService;
    }

    public List<ScholarshipDtos.ScholarshipView> listPublished(String lang, String search, String category, LiveStatus status, Long currentUserId) {
        String resolvedLang = SupportedLanguage.normalize(lang);
        List<Scholarship> all = scholarshipRepository.findByPublishedTrueAndActiveTrueAndArchivedFalseOrderByApplicationDeadlineAscIdDesc();
        List<Scholarship> filtered = all.stream()
                .filter(s -> category == null || category.isBlank() || category.equalsIgnoreCase("All") || s.getCategory().equalsIgnoreCase(category))
                .filter(s -> status == null || s.getLiveStatus() == status)
                .filter(s -> matchesQuery(s, search))
                .toList();
        return toViews(filtered, resolvedLang, currentUserId);
    }

    public List<ScholarshipDtos.ScholarshipView> listAllForAdmin(String lang) {
        return toViews(scholarshipRepository.findAll(), SupportedLanguage.normalize(lang), null);
    }

    public ScholarshipDtos.HighlightsResponse getHighlights(String lang, Long currentUserId) {
        String resolvedLang = SupportedLanguage.normalize(lang);
        List<Scholarship> discovered = scholarshipRepository.findByPublishedTrueAndExternallyDiscoveredTrueOrderByLastRetrievedAtDesc()
                .stream().limit(6).toList();
        List<Scholarship> closingSoon = scholarshipRepository.findByPublishedTrueAndLiveStatusInOrderByApplicationDeadlineAsc(
                List.of(LiveStatus.CLOSING_SOON, LiveStatus.CURRENTLY_OPEN)).stream().limit(6).toList();
        return new ScholarshipDtos.HighlightsResponse(
                toViews(discovered, resolvedLang, currentUserId),
                toViews(closingSoon, resolvedLang, currentUserId)
        );
    }

    public ScholarshipDtos.ScholarshipView getById(Long id, String lang, Long currentUserId) {
        Scholarship scholarship = scholarshipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Scholarship not found"));
        return toViews(List.of(scholarship), SupportedLanguage.normalize(lang), currentUserId).get(0);
    }

    @Transactional
    public ScholarshipDtos.ScholarshipView create(ScholarshipDtos.ScholarshipUpsertRequest request, Long adminUserId) {
        Scholarship s = new Scholarship();
        applyRequest(s, request);
        s.setExternallyDiscovered(false);
        s.setSample(false);
        s.setContentHash(computeHash(s.getTitle(), s.getProviderName(), s.getOfficialWebsiteUrl()));
        s = scholarshipRepository.save(s);

        ScholarshipVerification verification = new ScholarshipVerification();
        verification.setScholarshipId(s.getId());
        verification.setVerificationStatus(request.datesVerified() ? VerificationStatus.VERIFIED : VerificationStatus.PENDING);
        verification.setOfficialProviderUrl(s.getOfficialWebsiteUrl());
        verification.setReferenceArticleUrl(s.getSourceReferenceUrl());
        verification.setOfficialDomainVerified(s.isOfficialDomain());
        if (request.datesVerified()) {
            verification.setLastVerifiedAt(Instant.now());
            verification.setVerifiedByUserId(adminUserId);
        }
        verificationRepository.save(verification);

        if (s.isPublished()) {
            List<User> students = userRepository.findByRoleAndActiveTrue(UserRole.STUDENT);
            emailService.sendBulkNewScholarshipAlerts(s, students);
        }

        return getById(s.getId(), "en", null);
    }

    @Transactional
    public ScholarshipDtos.ScholarshipView update(Long id, ScholarshipDtos.ScholarshipUpsertRequest request, Long adminUserId) {
        Scholarship s = scholarshipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Scholarship not found"));
        LocalDate oldDeadline = s.getApplicationDeadline();
        String oldUrl = s.getOfficialWebsiteUrl();
        applyRequest(s, request);
        s = scholarshipRepository.save(s);

        ScholarshipVerification verification = verificationRepository.findByScholarshipId(s.getId()).orElseGet(() -> {
            ScholarshipVerification v = new ScholarshipVerification();
            v.setScholarshipId(id);
            return v;
        });
        verification.setOfficialProviderUrl(s.getOfficialWebsiteUrl());
        verification.setReferenceArticleUrl(s.getSourceReferenceUrl());
        verification.setOfficialDomainVerified(s.isOfficialDomain());
        if (request.datesVerified()) {
            verification.setVerificationStatus(VerificationStatus.VERIFIED);
            verification.setLastVerifiedAt(Instant.now());
            verification.setVerifiedByUserId(adminUserId);
        }
        verificationRepository.save(verification);

        if (!Objects.equals(oldDeadline, s.getApplicationDeadline()) || !Objects.equals(oldUrl, s.getOfficialWebsiteUrl())) {
            notifyFavouritedUsers(s, "Scholarship details (deadline or official link) were updated.");
        }
        return getById(s.getId(), "en", null);
    }

    @Transactional
    public void delete(Long id) {
        if (!scholarshipRepository.existsById(id)) {
            throw new ResourceNotFoundException("Scholarship not found");
        }
        scholarshipRepository.deleteById(id);
    }

    @Transactional
    public ScholarshipTranslation upsertTranslation(Long scholarshipId, ScholarshipDtos.TranslationRequest request) {
        if (!scholarshipRepository.existsById(scholarshipId)) {
            throw new ResourceNotFoundException("Scholarship not found");
        }
        String lang = SupportedLanguage.normalize(request.languageCode());
        ScholarshipTranslation translation = translationRepository.findByScholarshipIdAndLanguageCode(scholarshipId, lang)
                .orElseGet(ScholarshipTranslation::new);
        translation.setScholarshipId(scholarshipId);
        translation.setLanguageCode(lang);
        translation.setTitle(urlValidationService.sanitizePlainText(request.title()));
        translation.setDescription(urlValidationService.sanitizePlainText(request.description()));
        translation.setEligibility(urlValidationService.sanitizePlainText(request.eligibility()));
        translation.setInstructions(urlValidationService.sanitizePlainText(request.instructions()));
        translation.setReviewed(request.reviewed());
        translation.setTranslationSource(request.translationSource() != null ? request.translationSource() : "MANUAL");
        return translationRepository.save(translation);
    }

    public List<ScholarshipTranslation> listTranslations(Long scholarshipId) {
        return translationRepository.findByScholarshipId(scholarshipId);
    }

    @Transactional
    public boolean toggleFavourite(Long userId, Long scholarshipId) {
        if (!scholarshipRepository.existsById(scholarshipId)) {
            throw new ResourceNotFoundException("Scholarship not found");
        }
        Optional<ScholarshipFavourite> existing = favouriteRepository.findByUserIdAndScholarshipId(userId, scholarshipId);
        if (existing.isPresent()) {
            favouriteRepository.delete(existing.get());
            return false;
        }
        favouriteRepository.save(new ScholarshipFavourite(userId, scholarshipId));
        return true;
    }

    public List<ScholarshipDtos.ScholarshipView> listFavourites(Long userId, String lang) {
        List<Long> ids = favouriteRepository.findByUserId(userId).stream()
                .map(ScholarshipFavourite::getScholarshipId).toList();
        if (ids.isEmpty()) {
            return List.of();
        }
        return toViews(scholarshipRepository.findAllById(ids), SupportedLanguage.normalize(lang), userId);
    }

    public List<ScholarshipDtos.ScholarshipView> toViews(List<Scholarship> scholarships, String lang, Long currentUserId) {
        if (scholarships.isEmpty()) {
            return List.of();
        }
        List<Long> ids = scholarships.stream().map(Scholarship::getId).toList();
        Map<Long, ScholarshipTranslation> translationMap = "en".equals(lang)
                ? Map.of()
                : translationRepository.findByScholarshipIdInAndLanguageCode(ids, lang).stream()
                        .collect(Collectors.toMap(ScholarshipTranslation::getScholarshipId, t -> t, (a, b) -> a));

        Set<Long> favIds = currentUserId == null
                ? Set.of()
                : favouriteRepository.findByUserId(currentUserId).stream()
                        .map(ScholarshipFavourite::getScholarshipId)
                        .collect(Collectors.toSet());

        Map<Long, ScholarshipVerification> verifications = new HashMap<>();
        for (Long id : ids) {
            verificationRepository.findByScholarshipId(id).ifPresent(v -> verifications.put(id, v));
        }

        return scholarships.stream().map(s -> {
            ScholarshipTranslation tr = translationMap.get(s.getId());
            boolean fallback = !"en".equals(lang) && tr == null;
            ScholarshipVerification v = verifications.get(s.getId());

            String title = tr != null && tr.getTitle() != null ? tr.getTitle() : s.getTitle();
            String desc = tr != null && tr.getDescription() != null ? tr.getDescription() : s.getDescription();
            String elig = tr != null && tr.getEligibility() != null && !tr.getEligibility().isBlank()
                    ? tr.getEligibility() : s.getEligibilitySummary();
            String instr = tr != null && tr.getInstructions() != null && !tr.getInstructions().isBlank()
                    ? tr.getInstructions() : s.getInstructions();

            return new ScholarshipDtos.ScholarshipView(
                    s.getId(),
                    title,
                    s.getTitle(),
                    s.getProviderName(),
                    s.getProviderType(),
                    s.getCategory(),
                    s.getAmountDisplay(),
                    desc,
                    elig,
                    instr,
                    parseRequiredDocuments(s),
                    s.getOfficialWebsiteUrl(),
                    s.getApplicationPortalUrl(),
                    s.getSourceReferenceUrl(),
                    s.isOfficialDomain(),
                    s.getEducationalQualification(),
                    s.getEducationLevel(),
                    s.getEligibleCourses(),
                    s.getEligibleStudyYears(),
                    s.getInstitutionTypes(),
                    s.getMinPercentage(),
                    s.getMaxPercentage(),
                    s.getMinCgpa(),
                    s.getMaxCgpa(),
                    s.getMinIncome(),
                    s.getMaxFamilyIncome(),
                    s.getEligibleStates(),
                    s.getEligibleCategories(),
                    s.getEligibleGender(),
                    s.isFirstGraduateRequired(),
                    s.isRuralOnly(),
                    s.isMinorityRequired(),
                    s.getApplicationStartDate(),
                    s.getApplicationDeadline(),
                    s.getLiveStatus(),
                    s.isActive(),
                    s.isArchived(),
                    s.isPublished(),
                    s.isExternallyDiscovered(),
                    s.isSample(),
                    s.getLastRetrievedAt(),
                    v != null ? v.getVerificationStatus() : VerificationStatus.PENDING,
                    v != null ? v.getLastVerifiedAt() : null,
                    tr != null ? lang : "en",
                    fallback,
                    favIds.contains(s.getId())
            );
        }).toList();
    }

    public static List<String> parseRequiredDocuments(Scholarship s) {
        if (s.getRequiredDocuments() != null && !s.getRequiredDocuments().isBlank()) {
            return Arrays.stream(s.getRequiredDocuments().split(","))
                    .map(String::trim)
                    .filter(str -> !str.isEmpty())
                    .toList();
        }
        List<String> defaults = new ArrayList<>(List.of("TENTH_CERTIFICATE", "TWELFTH_CERTIFICATE", "COLLEGE_MARKSHEET", "AADHAAR_CARD"));
        if (s.getMaxFamilyIncome() != null) defaults.add("INCOME_CERTIFICATE");
        if (s.getEligibleCategories() != null && !s.getEligibleCategories().isBlank() && !s.getEligibleCategories().equalsIgnoreCase("All")) {
            defaults.add("COMMUNITY_CERTIFICATE");
        }
        if (s.isFirstGraduateRequired()) defaults.add("FIRST_GRADUATE_CERTIFICATE");
        if (s.isRuralOnly()) defaults.add("DOMICILE_PROOF");
        if (s.isMinorityRequired()) defaults.add("MINORITY_CERTIFICATE");
        return defaults;
    }

    private void applyRequest(Scholarship s, ScholarshipDtos.ScholarshipUpsertRequest req) {
        String officialUrl = urlValidationService.validateAndNormalizeHttpUrl(req.officialWebsiteUrl());
        String portalUrl = urlValidationService.validateAndNormalizeHttpUrl(req.applicationPortalUrl());
        String refUrl = urlValidationService.validateAndNormalizeHttpUrl(req.sourceReferenceUrl());

        s.setTitle(urlValidationService.sanitizePlainText(req.title()));
        s.setProviderName(urlValidationService.sanitizePlainText(req.providerName()));
        s.setProviderType(req.providerType() != null ? req.providerType() : ProviderType.PRIVATE);
        s.setCategory(urlValidationService.sanitizePlainText(req.category()));
        s.setAmountDisplay(urlValidationService.sanitizePlainText(req.amountDisplay()));
        s.setAmountMin(req.amountMin());
        s.setAmountMax(req.amountMax());
        s.setDescription(urlValidationService.sanitizePlainText(req.description()));
        s.setEligibilitySummary(urlValidationService.sanitizePlainText(req.eligibilitySummary()));
        s.setInstructions(urlValidationService.sanitizePlainText(req.instructions()));
        if (req.requiredDocuments() != null && !req.requiredDocuments().isEmpty()) {
            s.setRequiredDocuments(String.join(",", req.requiredDocuments()));
        }
        s.setOfficialWebsiteUrl(officialUrl);
        s.setApplicationPortalUrl(portalUrl != null ? portalUrl : officialUrl);
        s.setSourceReferenceUrl(refUrl);
        s.setOfficialDomain(urlValidationService.isOfficialDomain(officialUrl));
        s.setEducationalQualification(urlValidationService.sanitizePlainText(req.educationalQualification()));
        s.setEducationLevel(urlValidationService.sanitizePlainText(req.educationLevel()));
        s.setEligibleCourses(urlValidationService.sanitizePlainText(req.eligibleCourses()));
        s.setEligibleStudyYears(req.eligibleStudyYears() != null && !req.eligibleStudyYears().isBlank() ? req.eligibleStudyYears() : "All");
        s.setInstitutionTypes(req.institutionTypes() != null && !req.institutionTypes().isBlank() ? req.institutionTypes() : "All");
        s.setMinPercentage(req.minPercentage());
        s.setMaxPercentage(req.maxPercentage());
        s.setMinCgpa(req.minCgpa());
        s.setMaxCgpa(req.maxCgpa());
        s.setMinIncome(req.minIncome());
        s.setMaxFamilyIncome(req.maxFamilyIncome());
        s.setEligibleStates(urlValidationService.sanitizePlainText(req.eligibleStates()));
        s.setEligibleCategories(urlValidationService.sanitizePlainText(req.eligibleCategories()));
        s.setEligibleGender(req.eligibleGender() != null && !req.eligibleGender().isBlank() ? req.eligibleGender() : "All");
        s.setFirstGraduateRequired(req.firstGraduateRequired());
        s.setRuralOnly(req.ruralOnly());
        s.setMinorityRequired(req.minorityRequired());
        s.setApplicationStartDate(req.applicationStartDate());
        s.setApplicationDeadline(req.applicationDeadline());
        s.setActive(req.active());
        s.setArchived(req.archived());
        s.setPublished(req.published() && !req.archived());
        s.setLiveStatus(statusCalculator.calculateStatus(
                req.applicationStartDate(), req.applicationDeadline(), req.datesVerified(), req.active() && !req.archived(), LocalDate.now()));
    }

    private void notifyFavouritedUsers(Scholarship s, String summary) {
        List<User> students = userRepository.findByRoleAndActiveTrue(UserRole.STUDENT);
        for (User student : students) {
            if (favouriteRepository.existsByUserIdAndScholarshipId(student.getId(), s.getId())) {
                emailService.sendSavedScholarshipChangeAlert(student, s, summary);
            }
        }
    }

    private boolean matchesQuery(Scholarship s, String query) {
        if (query == null || query.isBlank()) {
            return true;
        }
        String q = query.toLowerCase(Locale.ROOT).trim();
        return (s.getTitle() != null && s.getTitle().toLowerCase(Locale.ROOT).contains(q))
                || (s.getProviderName() != null && s.getProviderName().toLowerCase(Locale.ROOT).contains(q))
                || (s.getDescription() != null && s.getDescription().toLowerCase(Locale.ROOT).contains(q));
    }

    public static String computeHash(String title, String provider, String officialUrl) {
        try {
            String raw = ((title == null ? "" : title.trim().toLowerCase(Locale.ROOT)) + "|"
                    + (provider == null ? "" : provider.trim().toLowerCase(Locale.ROOT)) + "|"
                    + (officialUrl == null ? "" : officialUrl.trim().toLowerCase(Locale.ROOT)));
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception ex) {
            return UUID.randomUUID().toString().replace("-", "");
        }
    }
}
