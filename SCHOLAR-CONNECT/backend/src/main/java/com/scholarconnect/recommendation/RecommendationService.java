package com.scholarconnect.recommendation;

import com.scholarconnect.common.SupportedLanguage;
import com.scholarconnect.scholarship.*;
import com.scholarconnect.user.StudentProfile;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class RecommendationService {

    private static final String PRELIMINARY_DISCLAIMER =
            "Preliminary eligibility assessment based on your saved profile details. Final confirmation is subject to document verification.";

    private final ScholarshipRepository scholarshipRepository;
    private final ScholarshipService scholarshipService;

    public RecommendationService(ScholarshipRepository scholarshipRepository, ScholarshipService scholarshipService) {
        this.scholarshipRepository = scholarshipRepository;
        this.scholarshipService = scholarshipService;
    }

    public RecommendationResponse recommend(StudentProfile profile, Long userId, String lang) {
        String resolvedLang = SupportedLanguage.normalize(lang);
        List<Scholarship> published = scholarshipRepository.findByPublishedTrueAndActiveTrueAndArchivedFalseOrderByApplicationDeadlineAscIdDesc();
        List<ScholarshipDtos.ScholarshipView> views = scholarshipService.toViews(published, resolvedLang, userId);

        Map<Long, Scholarship> entityMap = new HashMap<>();
        for (Scholarship s : published) {
            entityMap.put(s.getId(), s);
        }

        List<String> missingFields = detectMissingProfileFields(profile);
        List<RecommendedScholarshipItem> eligible = new ArrayList<>();
        List<RecommendedScholarshipItem> additionalInfoRequired = new ArrayList<>();
        List<RecommendedScholarshipItem> ineligible = new ArrayList<>();

        for (ScholarshipDtos.ScholarshipView view : views) {
            Scholarship s = entityMap.get(view.id());
            if (s == null) continue;
            if (s.getLiveStatus() == LiveStatus.CLOSED || s.getLiveStatus() == LiveStatus.EXPIRED) {
                continue;
            }

            Evaluation eval = evaluate(profile, s);
            RecommendedScholarshipItem item = new RecommendedScholarshipItem(
                    view,
                    eval.status(),
                    eval.score(),
                    eval.passedReasons(),
                    eval.missingReasons(),
                    eval.failedReasons()
            );

            switch (eval.status()) {
                case ELIGIBLE -> eligible.add(item);
                case ADDITIONAL_INFO_REQUIRED -> additionalInfoRequired.add(item);
                case NOT_ELIGIBLE -> ineligible.add(item);
            }
        }

        Comparator<RecommendedScholarshipItem> rankOrder = Comparator
                .comparingInt((RecommendedScholarshipItem r) -> statusPriority(r.scholarship().liveStatus()))
                .thenComparing(Comparator.comparingInt(RecommendedScholarshipItem::matchScore).reversed());

        eligible.sort(rankOrder);
        additionalInfoRequired.sort(rankOrder);

        return new RecommendationResponse(
                !eligible.isEmpty(),
                PRELIMINARY_DISCLAIMER,
                missingFields,
                published.size(),
                eligible.size(),
                additionalInfoRequired.size(),
                ineligible.size(),
                eligible,
                additionalInfoRequired,
                ineligible
        );
    }

    public RecommendedScholarshipItem evaluateSingle(StudentProfile profile, Scholarship s, Long userId, String lang) {
        ScholarshipDtos.ScholarshipView view = scholarshipService.toViews(List.of(s), SupportedLanguage.normalize(lang), userId).get(0);
        Evaluation eval = evaluate(profile, s);
        return new RecommendedScholarshipItem(
                view,
                eval.status(),
                eval.score(),
                eval.passedReasons(),
                eval.missingReasons(),
                eval.failedReasons()
        );
    }

    private Evaluation evaluate(StudentProfile profile, Scholarship s) {
        List<String> passed = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        List<String> failed = new ArrayList<>();
        int score = 60;

        // 1. Live availability
        if (s.getLiveStatus() == LiveStatus.CURRENTLY_OPEN || s.getLiveStatus() == LiveStatus.CLOSING_SOON) {
            score += 8;
            passed.add("Scholarship is currently accepting applications");
        } else if (s.getLiveStatus() == LiveStatus.CLOSED || s.getLiveStatus() == LiveStatus.EXPIRED) {
            failed.add("Scholarship deadline has passed or application window is closed");
        } else if (s.getLiveStatus() == LiveStatus.VERIFICATION_REQUIRED) {
            missing.add("Application dates require verification");
        }

        // 2. Family income condition (income <= maxFamilyIncome passes)
        if (s.getMaxFamilyIncome() != null || s.getMinIncome() != null) {
            if (profile.getAnnualIncome() == null) {
                missing.add("Annual family income is missing in your profile");
            } else {
                boolean incomeOk = true;
                if (s.getMaxFamilyIncome() != null && profile.getAnnualIncome().compareTo(s.getMaxFamilyIncome()) > 0) {
                    incomeOk = false;
                    failed.add("Annual family income (₹" + profile.getAnnualIncome().toPlainString() + ") exceeds maximum limit ₹" + s.getMaxFamilyIncome().toPlainString());
                }
                if (s.getMinIncome() != null && profile.getAnnualIncome().compareTo(s.getMinIncome()) < 0) {
                    incomeOk = false;
                    failed.add("Annual family income (₹" + profile.getAnnualIncome().toPlainString() + ") is below minimum ₹" + s.getMinIncome().toPlainString());
                }
                if (incomeOk) {
                    score += 10;
                    passed.add("Annual family income (₹" + profile.getAnnualIncome().toPlainString() + ") is within limit (<= ₹"
                            + (s.getMaxFamilyIncome() != null ? s.getMaxFamilyIncome().toPlainString() : "N/A") + ")");
                }
            }
        }

        // 3. Academic score comparison (Percentage compared ONLY with Percentage; CGPA compared ONLY with CGPA)
        String grading = profile.getGradingSystem() == null ? "PERCENTAGE" : profile.getGradingSystem().trim().toUpperCase(Locale.ROOT);
        if ("CGPA".equals(grading)) {
            if (s.getMinCgpa() != null || s.getMaxCgpa() != null) {
                if (profile.getCgpa() == null) {
                    missing.add("CGPA value is missing in your profile");
                } else {
                    boolean cgpaOk = true;
                    if (s.getMinCgpa() != null && profile.getCgpa().compareTo(s.getMinCgpa()) < 0) {
                        cgpaOk = false;
                        failed.add("CGPA (" + profile.getCgpa() + "/10) is below required minimum " + s.getMinCgpa() + "/10");
                    }
                    if (s.getMaxCgpa() != null && profile.getCgpa().compareTo(s.getMaxCgpa()) > 0) {
                        cgpaOk = false;
                        failed.add("CGPA (" + profile.getCgpa() + "/10) exceeds maximum " + s.getMaxCgpa() + "/10");
                    }
                    if (cgpaOk) {
                        score += 12;
                        passed.add("CGPA (" + profile.getCgpa() + "/10) meets minimum " + s.getMinCgpa() + "/10 requirement");
                    }
                }
            } else if (s.getMinPercentage() != null) {
                // Never compare 8.5 CGPA directly against 85%
                missing.add("Scholarship defines percentage threshold (" + s.getMinPercentage() + "%) without a CGPA scale; update percentage in profile or verify conversion");
            }
        } else {
            if (s.getMinPercentage() != null || s.getMaxPercentage() != null) {
                if (profile.getPercentage() == null) {
                    missing.add("Academic percentage is missing in your profile");
                } else {
                    boolean pctOk = true;
                    if (s.getMinPercentage() != null && profile.getPercentage().compareTo(s.getMinPercentage()) < 0) {
                        pctOk = false;
                        failed.add("Academic score (" + profile.getPercentage() + "%) is below minimum " + s.getMinPercentage() + "%");
                    }
                    if (s.getMaxPercentage() != null && profile.getPercentage().compareTo(s.getMaxPercentage()) > 0) {
                        pctOk = false;
                        failed.add("Academic score (" + profile.getPercentage() + "%) exceeds maximum " + s.getMaxPercentage() + "%");
                    }
                    if (pctOk) {
                        score += 12;
                        passed.add("Academic percentage (" + profile.getPercentage() + "%) meets minimum " + s.getMinPercentage() + "% requirement");
                    }
                }
            }
        }

        // 4. Gender
        if (s.getEligibleGender() != null && !s.getEligibleGender().isBlank() && !s.getEligibleGender().equalsIgnoreCase("All")) {
            if (isBlank(profile.getGender())) {
                missing.add("Gender is missing in your profile");
            } else if (profile.getGender().equalsIgnoreCase(s.getEligibleGender())) {
                score += 5;
                passed.add("Matches gender criteria (" + s.getEligibleGender() + ")");
            } else {
                failed.add("Restricted to " + s.getEligibleGender() + " students");
            }
        }

        // 5. Community (evaluated separately from minority status)
        if (s.getEligibleCategories() != null && !s.getEligibleCategories().isBlank() && !s.getEligibleCategories().equalsIgnoreCase("All")) {
            if (isBlank(profile.getCommunity())) {
                missing.add("Community category is missing in your profile");
            } else if (containsIgnoreCaseToken(s.getEligibleCategories(), profile.getCommunity())) {
                score += 6;
                passed.add("Community (" + profile.getCommunity() + ") is eligible");
            } else {
                failed.add("Community (" + profile.getCommunity() + ") does not match required categories (" + s.getEligibleCategories() + ")");
            }
        }

        // 6. Minority status (separate dedicated field, never inferred from BC/MBC/SC/ST)
        if (s.isMinorityRequired()) {
            if (profile.isMinorityStatus()) {
                score += 6;
                passed.add("Verified minority status matches requirement");
            } else {
                failed.add("Requires verified minority status");
            }
        }

        // 7. First graduate status
        if (s.isFirstGraduateRequired()) {
            if (profile.isFirstGraduate()) {
                score += 6;
                passed.add("First-generation graduate requirement met");
            } else {
                failed.add("Only open to first-generation graduate students");
            }
        }

        // 8. State / domicile
        if (s.getEligibleStates() != null && !s.getEligibleStates().isBlank() && !s.getEligibleStates().equalsIgnoreCase("All")) {
            if (isBlank(profile.getState())) {
                missing.add("State of domicile is missing in your profile");
            } else if (containsIgnoreCaseToken(s.getEligibleStates(), profile.getState())) {
                score += 6;
                passed.add("State of domicile (" + profile.getState() + ") matches");
            } else {
                failed.add("Only open to students from " + s.getEligibleStates());
            }
        }

        // 9. Rural area domicile
        if (s.isRuralOnly()) {
            if (profile.isRuralArea()) {
                score += 5;
                passed.add("Rural domicile requirement met");
            } else {
                failed.add("Restricted to students from rural areas");
            }
        }

        // 10. Education level
        if (s.getEducationLevel() != null && !s.getEducationLevel().isBlank() && !s.getEducationLevel().equalsIgnoreCase("All")) {
            if (isBlank(profile.getEducationLevel())) {
                missing.add("Education level is missing in your profile");
            } else if (profile.getEducationLevel().equalsIgnoreCase(s.getEducationLevel())) {
                score += 4;
                passed.add("Education level (" + profile.getEducationLevel() + ") matches");
            } else {
                failed.add("Requires education level: " + s.getEducationLevel());
            }
        }

        // 11. Course / Degree
        if (s.getEligibleCourses() != null && !s.getEligibleCourses().isBlank() && !s.getEligibleCourses().equalsIgnoreCase("All")) {
            if (isBlank(profile.getCourseName()) && isBlank(profile.getDepartment())) {
                missing.add("Course / Degree is missing in your profile");
            } else {
                String studentCourse = (nullToEmpty(profile.getCourseName()) + " " + nullToEmpty(profile.getDepartment())).trim();
                if (containsAnyTokenInText(s.getEligibleCourses(), studentCourse)) {
                    score += 6;
                    passed.add("Course (" + studentCourse + ") matches eligible programmes");
                } else {
                    failed.add("Course (" + studentCourse + ") is outside eligible programmes (" + s.getEligibleCourses() + ")");
                }
            }
        }

        // 12. Year of study
        if (s.getEligibleStudyYears() != null && !s.getEligibleStudyYears().isBlank() && !s.getEligibleStudyYears().equalsIgnoreCase("All")) {
            if (isBlank(profile.getCurrentYear())) {
                missing.add("Current year of study is missing in your profile");
            } else if (containsIgnoreCaseToken(s.getEligibleStudyYears(), profile.getCurrentYear())) {
                score += 4;
                passed.add("Year of study (" + profile.getCurrentYear() + ") is eligible");
            } else {
                failed.add("Study year (" + profile.getCurrentYear() + ") not in eligible years (" + s.getEligibleStudyYears() + ")");
            }
        }

        // 13. Institution type
        if (s.getInstitutionTypes() != null && !s.getInstitutionTypes().isBlank() && !s.getInstitutionTypes().equalsIgnoreCase("All")) {
            if (!isBlank(profile.getInstitutionType())) {
                if (containsIgnoreCaseToken(s.getInstitutionTypes(), profile.getInstitutionType())) {
                    score += 3;
                    passed.add("Institution type (" + profile.getInstitutionType() + ") matches");
                } else {
                    failed.add("Institution type (" + profile.getInstitutionType() + ") not in " + s.getInstitutionTypes());
                }
            }
        }

        EligibilityStatus resultStatus;
        if (!failed.isEmpty()) {
            resultStatus = EligibilityStatus.NOT_ELIGIBLE;
            score = Math.max(10, score - failed.size() * 18);
        } else if (!missing.isEmpty()) {
            resultStatus = EligibilityStatus.ADDITIONAL_INFO_REQUIRED;
            score = Math.min(85, score);
        } else {
            resultStatus = EligibilityStatus.ELIGIBLE;
            score = Math.min(99, score);
        }

        return new Evaluation(resultStatus, score, passed, missing, failed);
    }

    private List<String> detectMissingProfileFields(StudentProfile p) {
        List<String> missing = new ArrayList<>();
        String grading = p.getGradingSystem() == null ? "PERCENTAGE" : p.getGradingSystem().toUpperCase(Locale.ROOT);
        if ("CGPA".equals(grading)) {
            if (p.getCgpa() == null || p.getCgpa().compareTo(BigDecimal.ZERO) <= 0) missing.add("cgpa");
        } else {
            if (p.getPercentage() == null || p.getPercentage().compareTo(BigDecimal.ZERO) <= 0) missing.add("percentage");
        }
        if (p.getAnnualIncome() == null) missing.add("annualIncome");
        if (isBlank(p.getGender())) missing.add("gender");
        if (isBlank(p.getCommunity())) missing.add("community");
        if (isBlank(p.getEducationLevel())) missing.add("educationLevel");
        if (isBlank(p.getCourseName())) missing.add("courseName");
        if (isBlank(p.getCurrentYear())) missing.add("currentYear");
        if (isBlank(p.getState())) missing.add("state");
        return missing;
    }

    private boolean isBlank(String val) {
        return val == null || val.isBlank();
    }

    private String nullToEmpty(String val) {
        return val == null ? "" : val;
    }

    private boolean containsIgnoreCaseToken(String csv, String target) {
        String normTarget = target.trim().toLowerCase(Locale.ROOT);
        for (String part : csv.split(",")) {
            String p = part.trim().toLowerCase(Locale.ROOT);
            if (!p.isEmpty() && (p.equals(normTarget) || normTarget.contains(p) || p.contains(normTarget))) {
                return true;
            }
        }
        return false;
    }

    private boolean containsAnyTokenInText(String csv, String studentText) {
        String normText = studentText.toLowerCase(Locale.ROOT);
        for (String part : csv.split(",")) {
            String p = part.trim().toLowerCase(Locale.ROOT);
            if (!p.isEmpty() && normText.contains(p)) {
                return true;
            }
        }
        return false;
    }

    private int statusPriority(LiveStatus status) {
        return switch (status) {
            case CLOSING_SOON -> 0;
            case CURRENTLY_OPEN -> 1;
            case UPCOMING -> 2;
            case VERIFICATION_REQUIRED -> 3;
            case CLOSED, EXPIRED -> 4;
        };
    }

    public enum EligibilityStatus {
        ELIGIBLE,
        ADDITIONAL_INFO_REQUIRED,
        NOT_ELIGIBLE
    }

    private record Evaluation(
            EligibilityStatus status,
            int score,
            List<String> passedReasons,
            List<String> missingReasons,
            List<String> failedReasons
    ) {}

    public record RecommendedScholarshipItem(
            ScholarshipDtos.ScholarshipView scholarship,
            EligibilityStatus eligibilityStatus,
            int matchScore,
            List<String> reasons,
            List<String> unverifiedChecks,
            List<String> failedReasons
    ) {}

    public record RecommendationResponse(
            boolean hasMatches,
            String disclaimer,
            List<String> missingProfileFields,
            int totalEvaluated,
            int eligibleCount,
            int additionalInfoCount,
            int ineligibleCount,
            List<RecommendedScholarshipItem> recommendations,
            List<RecommendedScholarshipItem> additionalInfoRequired,
            List<RecommendedScholarshipItem> ineligible
    ) {}
}
