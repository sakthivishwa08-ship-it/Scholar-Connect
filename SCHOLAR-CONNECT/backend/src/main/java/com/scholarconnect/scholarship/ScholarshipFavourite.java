package com.scholarconnect.scholarship;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "scholarship_favourites",
       uniqueConstraints = @UniqueConstraint(name = "uk_favourites_user_scholarship", columnNames = {"user_id", "scholarship_id"}))
public class ScholarshipFavourite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "scholarship_id", nullable = false)
    private Long scholarshipId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public ScholarshipFavourite() {}

    public ScholarshipFavourite(Long userId, Long scholarshipId) {
        this.userId = userId;
        this.scholarshipId = scholarshipId;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getScholarshipId() { return scholarshipId; }
    public Instant getCreatedAt() { return createdAt; }
}
