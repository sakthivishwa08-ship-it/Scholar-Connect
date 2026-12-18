package com.scholarconnect.recommendation;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "eligibility_criteria")
public class EligibilityCriterion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "min_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal minPercentage = BigDecimal.valueOf(60);

    @Column(name = "max_family_income", nullable = false, precision = 14, scale = 2)
    private BigDecimal maxFamilyIncome = BigDecimal.valueOf(300000);

    @Column(name = "eligible_communities", nullable = false, length = 255)
    private String eligibleCommunities = "All";

    @Column(name = "eligible_courses", nullable = false, length = 255)
    private String eligibleCourses = "All";

    @Column(name = "eligible_study_years", nullable = false, length = 120)
    private String eligibleStudyYears = "1st to 4th year";

    @Column(name = "min_age", nullable = false)
    private int minAge = 17;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @PrePersist
    @PreUpdate
    public void onSave() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getMinPercentage() { return minPercentage; }
    public void setMinPercentage(BigDecimal minPercentage) { this.minPercentage = minPercentage; }
    public BigDecimal getMaxFamilyIncome() { return maxFamilyIncome; }
    public void setMaxFamilyIncome(BigDecimal maxFamilyIncome) { this.maxFamilyIncome = maxFamilyIncome; }
    public String getEligibleCommunities() { return eligibleCommunities; }
    public void setEligibleCommunities(String eligibleCommunities) { this.eligibleCommunities = eligibleCommunities; }
    public String getEligibleCourses() { return eligibleCourses; }
    public void setEligibleCourses(String eligibleCourses) { this.eligibleCourses = eligibleCourses; }
    public String getEligibleStudyYears() { return eligibleStudyYears; }
    public void setEligibleStudyYears(String eligibleStudyYears) { this.eligibleStudyYears = eligibleStudyYears; }
    public int getMinAge() { return minAge; }
    public void setMinAge(int minAge) { this.minAge = minAge; }
}
