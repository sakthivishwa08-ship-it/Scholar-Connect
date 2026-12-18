package com.scholarconnect.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "scholarships")
public class Scholarship {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false) private String name;
    private String provider;
    @Column(length=2000) private String description;
    private BigDecimal amount;
    private LocalDate startDate;
    private LocalDate deadline;
    private String category;
    private String status;
    private Boolean published;
    private Boolean active;

    private BigDecimal maxFamilyIncome;
    private BigDecimal minAcademicMarks;
    @Column(length=500) private String eligibleCommunities;
    @Column(length=500) private String eligibleEducationLevels;
    @Column(length=1000) private String eligibleCourses;
    @Column(length=500) private String eligibleYears;
    @Column(length=500) private String eligibleInstitutionTypes;
    @Column(length=1000) private String eligibleStates;
    @Column(length=500) private String department;
    @Column(length=500) private String requiredDocuments;
    @Column(length=500) private String acceptedGradingSystem;
    private BigDecimal maxCgpaScale;
    @Column(length=500) private String cgpaConversionRule;

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getProvider(){return provider;} public void setProvider(String provider){this.provider=provider;}
    public String getDescription(){return description;} public void setDescription(String description){this.description=description;}
    public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal amount){this.amount=amount;}
    public LocalDate getStartDate(){return startDate;} public void setStartDate(LocalDate startDate){this.startDate=startDate;}
    public LocalDate getDeadline(){return deadline;} public void setDeadline(LocalDate deadline){this.deadline=deadline;}
    public String getCategory(){return category;} public void setCategory(String category){this.category=category;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
    public Boolean isPublished(){return published;} public void setPublished(Boolean published){this.published=published;}
    public Boolean isActive(){return active;} public void setActive(Boolean active){this.active=active;}
    public BigDecimal getMaxFamilyIncome(){return maxFamilyIncome;} public void setMaxFamilyIncome(BigDecimal maxFamilyIncome){this.maxFamilyIncome=maxFamilyIncome;}
    public BigDecimal getMinAcademicMarks(){return minAcademicMarks;} public void setMinAcademicMarks(BigDecimal minAcademicMarks){this.minAcademicMarks=minAcademicMarks;}
    public String getEligibleCommunities(){return eligibleCommunities;} public void setEligibleCommunities(String eligibleCommunities){this.eligibleCommunities=eligibleCommunities;}
    public String getEligibleEducationLevels(){return eligibleEducationLevels;} public void setEligibleEducationLevels(String eligibleEducationLevels){this.eligibleEducationLevels=eligibleEducationLevels;}
    public String getEligibleCourses(){return eligibleCourses;} public void setEligibleCourses(String eligibleCourses){this.eligibleCourses=eligibleCourses;}
    public String getEligibleYears(){return eligibleYears;} public void setEligibleYears(String eligibleYears){this.eligibleYears=eligibleYears;}
    public String getEligibleInstitutionTypes(){return eligibleInstitutionTypes;} public void setEligibleInstitutionTypes(String eligibleInstitutionTypes){this.eligibleInstitutionTypes=eligibleInstitutionTypes;}
    public String getEligibleStates(){return eligibleStates;} public void setEligibleStates(String eligibleStates){this.eligibleStates=eligibleStates;}
    public String getDepartment(){return department;} public void setDepartment(String department){this.department=department;}
    public String getRequiredDocuments(){return requiredDocuments;} public void setRequiredDocuments(String requiredDocuments){this.requiredDocuments=requiredDocuments;}
    public String getAcceptedGradingSystem(){return acceptedGradingSystem;} public void setAcceptedGradingSystem(String acceptedGradingSystem){this.acceptedGradingSystem=acceptedGradingSystem;}
    public BigDecimal getMaxCgpaScale(){return maxCgpaScale;} public void setMaxCgpaScale(BigDecimal maxCgpaScale){this.maxCgpaScale=maxCgpaScale;}
    public String getCgpaConversionRule(){return cgpaConversionRule;} public void setCgpaConversionRule(String cgpaConversionRule){this.cgpaConversionRule=cgpaConversionRule;}
}
