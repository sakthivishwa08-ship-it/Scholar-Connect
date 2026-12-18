package com.scholarconnect.scholarship;

import com.scholarconnect.discovery.VerificationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class ScholarshipDtos {
    private ScholarshipDtos() {}

    public record ScholarshipView(
            Long id,
            String title,
            String originalTitle,
            String providerName,
            ProviderType providerType,
            String category,
            String amountDisplay,
            String description,
            String eligibilitySummary,
            String instructions,
            List<String> requiredDocuments,
            String officialWebsiteUrl,
            String applicationPortalUrl,
            String sourceReferenceUrl,
            boolean officialDomain,
            String educationalQualification,
            String educationLevel,
            String eligibleCourses,
            String eligibleStudyYears,
            String institutionTypes,
            BigDecimal minPercentage,
            BigDecimal maxPercentage,
            BigDecimal minCgpa,
            BigDecimal maxCgpa,
            BigDecimal minIncome,
            BigDecimal maxFamilyIncome,
            String eligibleStates,
            String eligibleCategories,
            String eligibleGender,
            boolean firstGraduateRequired,
            boolean ruralOnly,
            boolean minorityRequired,
            LocalDate applicationStartDate,
            LocalDate applicationDeadline,
            LiveStatus liveStatus,
            boolean active,
            boolean archived,
            boolean published,
            boolean externallyDiscovered,
            boolean sample,
            Instant lastRetrievedAt,
            VerificationStatus verificationStatus,
            Instant lastVerifiedAt,
            String resolvedLanguage,
            boolean translationFallbackUsed,
            boolean favourite
    ) {}

    public record ScholarshipUpsertRequest(
            @NotBlank @Size(max = 255) String title,
            @NotBlank @Size(max = 200) String providerName,
            ProviderType providerType,
            @NotBlank @Size(max = 80) String category,
            String amountDisplay,
            BigDecimal amountMin,
            BigDecimal amountMax,
            @NotBlank String description,
            String eligibilitySummary,
            String instructions,
            List<String> requiredDocuments,
            String officialWebsiteUrl,
            String applicationPortalUrl,
            String sourceReferenceUrl,
            String educationalQualification,
            String educationLevel,
            String eligibleCourses,
            String eligibleStudyYears,
            String institutionTypes,
            BigDecimal minPercentage,
            BigDecimal maxPercentage,
            BigDecimal minCgpa,
            BigDecimal maxCgpa,
            BigDecimal minIncome,
            BigDecimal maxFamilyIncome,
            String eligibleStates,
            String eligibleCategories,
            String eligibleGender,
            boolean firstGraduateRequired,
            boolean ruralOnly,
            boolean minorityRequired,
            LocalDate applicationStartDate,
            LocalDate applicationDeadline,
            boolean active,
            boolean archived,
            boolean datesVerified,
            boolean published
    ) {}

    public record TranslationRequest(
            @NotBlank String languageCode,
            @NotBlank @Size(max = 255) String title,
            @NotBlank String description,
            String eligibility,
            String instructions,
            boolean reviewed,
            String translationSource
    ) {}

    public record HighlightsResponse(
            List<ScholarshipView> recentlyDiscovered,
            List<ScholarshipView> closingSoon
    ) {}

    public record PublicStatsResponse(
            long publishedScholarships,
            long registeredStudents,
            long submittedApplications,
            long approvedApplications
    ) {}
}
