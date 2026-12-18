package com.scholarconnect.recommendation;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "applications",
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_applications_code", columnNames = "application_code"),
           @UniqueConstraint(name = "uk_applications_user_scholarship", columnNames = {"user_id", "scholarship_id"})
       })
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_code", nullable = false, unique = true, length = 40)
    private String applicationCode;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "scholarship_id", nullable = false)
    private Long scholarshipId;

    @Column(nullable = false, length = 40)
    private String status = "DRAFT";

    @Column(name = "current_step", nullable = false)
    private int currentStep = 1;

    @Column(name = "doc_verification_status", nullable = false, length = 40)
    private String docVerificationStatus = "PENDING";

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "admin_remarks", columnDefinition = "TEXT")
    private String adminRemarks;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(name = "requested_document_types", length = 255)
    private String requestedDocumentTypes;

    @Column(name = "reviewed_by_user_id")
    private Long reviewedByUserId;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Column(name = "submitted_at", nullable = false, updatable = false)
    private Instant submittedAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        this.submittedAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getApplicationCode() { return applicationCode; }
    public void setApplicationCode(String applicationCode) { this.applicationCode = applicationCode; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getScholarshipId() { return scholarshipId; }
    public void setScholarshipId(Long scholarshipId) { this.scholarshipId = scholarshipId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getCurrentStep() { return currentStep; }
    public void setCurrentStep(int currentStep) { this.currentStep = currentStep; }
    public String getDocVerificationStatus() { return docVerificationStatus; }
    public void setDocVerificationStatus(String docVerificationStatus) { this.docVerificationStatus = docVerificationStatus; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getAdminRemarks() { return adminRemarks; }
    public void setAdminRemarks(String adminRemarks) { this.adminRemarks = adminRemarks; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public String getRequestedDocumentTypes() { return requestedDocumentTypes; }
    public void setRequestedDocumentTypes(String requestedDocumentTypes) { this.requestedDocumentTypes = requestedDocumentTypes; }
    public Long getReviewedByUserId() { return reviewedByUserId; }
    public void setReviewedByUserId(Long reviewedByUserId) { this.reviewedByUserId = reviewedByUserId; }
    public Instant getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(Instant reviewedAt) { this.reviewedAt = reviewedAt; }
    public Instant getSubmittedAt() { return submittedAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
