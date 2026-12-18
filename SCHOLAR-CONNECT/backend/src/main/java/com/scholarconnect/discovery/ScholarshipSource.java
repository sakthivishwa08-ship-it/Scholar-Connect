package com.scholarconnect.discovery;

import com.scholarconnect.scholarship.ProviderType;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "scholarship_sources")
public class ScholarshipSource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(name = "source_type", nullable = false, length = 30)
    private String sourceType = "HTML";

    @Column(name = "source_url", nullable = false, unique = true, length = 500)
    private String sourceUrl;

    @Column(name = "official_website_url", length = 500)
    private String officialWebsiteUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider_type", nullable = false, length = 40)
    private ProviderType providerType = ProviderType.GOVERNMENT;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "robots_respected", nullable = false)
    private boolean robotsRespected = true;

    @Column(name = "rate_limit_ms", nullable = false)
    private int rateLimitMs = 1500;

    @Column(name = "last_retrieved_at")
    private Instant lastRetrievedAt;

    @Column(name = "last_status", length = 40)
    private String lastStatus;

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;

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
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }
    public String getOfficialWebsiteUrl() { return officialWebsiteUrl; }
    public void setOfficialWebsiteUrl(String officialWebsiteUrl) { this.officialWebsiteUrl = officialWebsiteUrl; }
    public ProviderType getProviderType() { return providerType; }
    public void setProviderType(ProviderType providerType) { this.providerType = providerType; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isRobotsRespected() { return robotsRespected; }
    public void setRobotsRespected(boolean robotsRespected) { this.robotsRespected = robotsRespected; }
    public int getRateLimitMs() { return rateLimitMs; }
    public void setRateLimitMs(int rateLimitMs) { this.rateLimitMs = rateLimitMs; }
    public Instant getLastRetrievedAt() { return lastRetrievedAt; }
    public void setLastRetrievedAt(Instant lastRetrievedAt) { this.lastRetrievedAt = lastRetrievedAt; }
    public String getLastStatus() { return lastStatus; }
    public void setLastStatus(String lastStatus) { this.lastStatus = lastStatus; }
    public String getLastError() { return lastError; }
    public void setLastError(String lastError) { this.lastError = lastError; }
}
