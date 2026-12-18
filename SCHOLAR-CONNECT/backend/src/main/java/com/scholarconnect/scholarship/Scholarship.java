package com.scholarconnect.scholarship;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "scholarships")
public class Scholarship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "provider_name", nullable = false, length = 200)
    private String providerName;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider_type", nullable = false, length = 40)
    private ProviderType providerType = ProviderType.GOVERNMENT;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(name = "amount_display", length = 100)
    private String amountDisplay;

    @Column(name = "amount_min", precision = 14, scale = 2)
    private BigDecimal amountMin;

    @Column(name = "amount_max", precision = 14, scale = 2)
    private BigDecimal amountMax;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "eligibility_summary", columnDefinition = "TEXT")
    private String eligibilitySummary;

    @Column(columnDefinition = "TEXT")
    private String instructions;

    @Column(name = "required_documents", columnDefinition = "TEXT")
    private String requiredDocuments;

    @Column(name = "official_website_url", length = 500)
    private String officialWebsiteUrl;

    @Column(name = "application_portal_url", length = 500)
    private String applicationPortalUrl;

    @Column(name = "source_reference_url", length = 500)
    private String sourceReferenceUrl;

    @Column(name = "is_official_domain", nullable = false)
    private boolean officialDomain = false;

    @Column(name = "source_id")
    private Long sourceId;

    @Column(name = "educational_qualification", length = 200)
    private String educationalQualification;

    @Column(name = "education_level", length = 80)
    private String educationLevel;

    @Column(name = "eligible_courses", length = 255)
    private String eligibleCourses;

    @Column(name = "eligible_study_years", length = 120)
    private String eligibleStudyYears = "All";

    @Column(name = "institution_types", length = 120)
    private String institutionTypes = "All";

    @Column(name = "min_percentage", precision = 5, scale = 2)
    private BigDecimal minPercentage;

    @Column(name = "min_cgpa", precision = 4, scale = 2)
    private BigDecimal minCgpa;

    @Column(name = "max_cgpa", precision = 4, scale = 2)
    private BigDecimal maxCgpa;

    @Column(name = "max_percentage", precision = 5, scale = 2)
    private BigDecimal maxPercentage;

    @Column(name = "min_income", precision = 14, scale = 2)
    private BigDecimal minIncome;

    @Column(name = "max_family_income", precision = 14, scale = 2)
    private BigDecimal maxFamilyIncome;

    @Column(name = "eligible_states", length = 255)
    private String eligibleStates;

    @Column(name = "eligible_categories", length = 255)
    private String eligibleCategories;

    @Column(name = "eligible_gender", length = 20)
    private String eligibleGender = "All";

    @Column(name = "first_graduate_required", nullable = false)
    private boolean firstGraduateRequired = false;

    @Column(name = "rural_only", nullable = false)
    private boolean ruralOnly = false;

    @Column(name = "minority_required", nullable = false)
    private boolean minorityRequired = false;

    @Column(name = "application_start_date")
    private LocalDate applicationStartDate;

    @Column(name = "application_deadline")
    private LocalDate applicationDeadline;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private boolean archived = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "live_status", nullable = false, length = 40)
    private LiveStatus liveStatus = LiveStatus.VERIFICATION_REQUIRED;

    @Column(name = "is_published", nullable = false)
    private boolean published = false;

    @Column(name = "is_externally_discovered", nullable = false)
    private boolean externallyDiscovered = false;

    @Column(name = "is_sample", nullable = false)
    private boolean sample = false;

    @Column(name = "content_hash", unique = true, length = 64)
    private String contentHash;

    @Column(name = "last_retrieved_at")
    private Instant lastRetrievedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }
    public ProviderType getProviderType() { return providerType; }
    public void setProviderType(ProviderType providerType) { this.providerType = providerType; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getAmountDisplay() { return amountDisplay; }
    public void setAmountDisplay(String amountDisplay) { this.amountDisplay = amountDisplay; }
    public BigDecimal getAmountMin() { return amountMin; }
    public void setAmountMin(BigDecimal amountMin) { this.amountMin = amountMin; }
    public BigDecimal getAmountMax() { return amountMax; }
    public void setAmountMax(BigDecimal amountMax) { this.amountMax = amountMax; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getEligibilitySummary() { return eligibilitySummary; }
    public void setEligibilitySummary(String eligibilitySummary) { this.eligibilitySummary = eligibilitySummary; }
    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }
    public String getRequiredDocuments() { return requiredDocuments; }
    public void setRequiredDocuments(String requiredDocuments) { this.requiredDocuments = requiredDocuments; }
    public String getOfficialWebsiteUrl() { return officialWebsiteUrl; }
    public void setOfficialWebsiteUrl(String officialWebsiteUrl) { this.officialWebsiteUrl = officialWebsiteUrl; }
    public String getApplicationPortalUrl() { return applicationPortalUrl; }
    public void setApplicationPortalUrl(String applicationPortalUrl) { this.applicationPortalUrl = applicationPortalUrl; }
    public String getSourceReferenceUrl() { return sourceReferenceUrl; }
    public void setSourceReferenceUrl(String sourceReferenceUrl) { this.sourceReferenceUrl = sourceReferenceUrl; }
    public boolean isOfficialDomain() { return officialDomain; }
    public void setOfficialDomain(boolean officialDomain) { this.officialDomain = officialDomain; }
    public Long getSourceId() { return sourceId; }
    public void setSourceId(Long sourceId) { this.sourceId = sourceId; }
    public String getEducationalQualification() { return educationalQualification; }
    public void setEducationalQualification(String educationalQualification) { this.educationalQualification = educationalQualification; }
    public String getEducationLevel() { return educationLevel; }
    public void setEducationLevel(String educationLevel) { this.educationLevel = educationLevel; }
    public String getEligibleCourses() { return eligibleCourses; }
    public void setEligibleCourses(String eligibleCourses) { this.eligibleCourses = eligibleCourses; }
    public String getEligibleStudyYears() { return eligibleStudyYears; }
    public void setEligibleStudyYears(String eligibleStudyYears) { this.eligibleStudyYears = eligibleStudyYears; }
    public String getInstitutionTypes() { return institutionTypes; }
    public void setInstitutionTypes(String institutionTypes) { this.institutionTypes = institutionTypes; }
    public BigDecimal getMinPercentage() { return minPercentage; }
    public void setMinPercentage(BigDecimal minPercentage) { this.minPercentage = minPercentage; }
    public BigDecimal getMinCgpa() { return minCgpa; }
    public void setMinCgpa(BigDecimal minCgpa) { this.minCgpa = minCgpa; }
    public BigDecimal getMaxCgpa() { return maxCgpa; }
    public void setMaxCgpa(BigDecimal maxCgpa) { this.maxCgpa = maxCgpa; }
    public BigDecimal getMaxPercentage() { return maxPercentage; }
    public void setMaxPercentage(BigDecimal maxPercentage) { this.maxPercentage = maxPercentage; }
    public BigDecimal getMinIncome() { return minIncome; }
    public void setMinIncome(BigDecimal minIncome) { this.minIncome = minIncome; }
    public BigDecimal getMaxFamilyIncome() { return maxFamilyIncome; }
    public void setMaxFamilyIncome(BigDecimal maxFamilyIncome) { this.maxFamilyIncome = maxFamilyIncome; }
    public String getEligibleStates() { return eligibleStates; }
    public void setEligibleStates(String eligibleStates) { this.eligibleStates = eligibleStates; }
    public String getEligibleCategories() { return eligibleCategories; }
    public void setEligibleCategories(String eligibleCategories) { this.eligibleCategories = eligibleCategories; }
    public String getEligibleGender() { return eligibleGender; }
    public void setEligibleGender(String eligibleGender) { this.eligibleGender = eligibleGender; }
    public boolean isFirstGraduateRequired() { return firstGraduateRequired; }
    public void setFirstGraduateRequired(boolean firstGraduateRequired) { this.firstGraduateRequired = firstGraduateRequired; }
    public boolean isRuralOnly() { return ruralOnly; }
    public void setRuralOnly(boolean ruralOnly) { this.ruralOnly = ruralOnly; }
    public boolean isMinorityRequired() { return minorityRequired; }
    public void setMinorityRequired(boolean minorityRequired) { this.minorityRequired = minorityRequired; }
    public LocalDate getApplicationStartDate() { return applicationStartDate; }
    public void setApplicationStartDate(LocalDate applicationStartDate) { this.applicationStartDate = applicationStartDate; }
    public LocalDate getApplicationDeadline() { return applicationDeadline; }
    public void setApplicationDeadline(LocalDate applicationDeadline) { this.applicationDeadline = applicationDeadline; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }
    public LiveStatus getLiveStatus() { return liveStatus; }
    public void setLiveStatus(LiveStatus liveStatus) { this.liveStatus = liveStatus; }
    public boolean isPublished() { return published; }
    public void setPublished(boolean published) { this.published = published; }
    public boolean isExternallyDiscovered() { return externallyDiscovered; }
    public void setExternallyDiscovered(boolean externallyDiscovered) { this.externallyDiscovered = externallyDiscovered; }
    public boolean isSample() { return sample; }
    public void setSample(boolean sample) { this.sample = sample; }
    public String getContentHash() { return contentHash; }
    public void setContentHash(String contentHash) { this.contentHash = contentHash; }
    public Instant getLastRetrievedAt() { return lastRetrievedAt; }
    public void setLastRetrievedAt(Instant lastRetrievedAt) { this.lastRetrievedAt = lastRetrievedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
