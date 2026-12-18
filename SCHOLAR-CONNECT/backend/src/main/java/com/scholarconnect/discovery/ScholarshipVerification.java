package com.scholarconnect.discovery;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "scholarship_verification")
public class ScholarshipVerification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "scholarship_id", nullable = false, unique = true)
    private Long scholarshipId;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 40)
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    @Column(name = "source_website", length = 255)
    private String sourceWebsite;

    @Column(name = "official_provider_url", length = 500)
    private String officialProviderUrl;

    @Column(name = "reference_article_url", length = 500)
    private String referenceArticleUrl;

    @Column(name = "official_domain_verified", nullable = false)
    private boolean officialDomainVerified = false;

    @Column(name = "last_retrieved_at")
    private Instant lastRetrievedAt;

    @Column(name = "last_verified_at")
    private Instant lastVerifiedAt;

    @Column(name = "verified_by_user_id")
    private Long verifiedByUserId;

    @Column(name = "verification_notes", columnDefinition = "TEXT")
    private String verificationNotes;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @PrePersist
    @PreUpdate
    public void onSave() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getScholarshipId() { return scholarshipId; }
    public void setScholarshipId(Long scholarshipId) { this.scholarshipId = scholarshipId; }
    public VerificationStatus getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(VerificationStatus verificationStatus) { this.verificationStatus = verificationStatus; }
    public String getSourceWebsite() { return sourceWebsite; }
    public void setSourceWebsite(String sourceWebsite) { this.sourceWebsite = sourceWebsite; }
    public String getOfficialProviderUrl() { return officialProviderUrl; }
    public void setOfficialProviderUrl(String officialProviderUrl) { this.officialProviderUrl = officialProviderUrl; }
    public String getReferenceArticleUrl() { return referenceArticleUrl; }
    public void setReferenceArticleUrl(String referenceArticleUrl) { this.referenceArticleUrl = referenceArticleUrl; }
    public boolean isOfficialDomainVerified() { return officialDomainVerified; }
    public void setOfficialDomainVerified(boolean officialDomainVerified) { this.officialDomainVerified = officialDomainVerified; }
    public Instant getLastRetrievedAt() { return lastRetrievedAt; }
    public void setLastRetrievedAt(Instant lastRetrievedAt) { this.lastRetrievedAt = lastRetrievedAt; }
    public Instant getLastVerifiedAt() { return lastVerifiedAt; }
    public void setLastVerifiedAt(Instant lastVerifiedAt) { this.lastVerifiedAt = lastVerifiedAt; }
    public Long getVerifiedByUserId() { return verifiedByUserId; }
    public void setVerifiedByUserId(Long verifiedByUserId) { this.verifiedByUserId = verifiedByUserId; }
    public String getVerificationNotes() { return verificationNotes; }
    public void setVerificationNotes(String verificationNotes) { this.verificationNotes = verificationNotes; }
    public Instant getUpdatedAt() { return updatedAt; }
}
