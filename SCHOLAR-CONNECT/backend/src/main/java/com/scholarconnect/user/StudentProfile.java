package com.scholarconnect.user;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "student_profiles")
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "student_name", length = 150)
    private String studentName;

    @Column(name = "name_as_per_aadhaar", length = 150)
    private String nameAsPerAadhaar;

    private LocalDate dob;

    @Column(length = 20)
    private String gender;

    @Column(name = "blood_group", length = 10)
    private String bloodGroup;

    @Column(length = 60)
    private String nationality;

    @Column(length = 60)
    private String religion;

    @Column(length = 40)
    private String community;

    @Column(length = 80)
    private String caste;

    @Column(name = "community_certificate_number", length = 80)
    private String communityCertificateNumber;

    @Column(name = "aadhaar_last4", length = 4)
    private String aadhaarLast4;

    @Column(name = "emis_number", length = 80)
    private String emisNumber;

    @Column(name = "first_graduate", nullable = false)
    private boolean firstGraduate = false;

    @Column(name = "disability_status", length = 120)
    private String disabilityStatus;

    @Column(name = "mobile_number", length = 20)
    private String mobileNumber;

    @Column(name = "permanent_address", columnDefinition = "TEXT")
    private String permanentAddress;

    @Column(name = "communication_address", columnDefinition = "TEXT")
    private String communicationAddress;

    @Column(length = 100)
    private String state;

    @Column(length = 100)
    private String district;

    @Column(length = 100)
    private String taluk;

    @Column(length = 100)
    private String village;

    @Column(length = 15)
    private String pincode;

    @Column(name = "father_name", length = 150)
    private String fatherName;

    @Column(name = "father_occupation", length = 120)
    private String fatherOccupation;

    @Column(name = "mother_name", length = 150)
    private String motherName;

    @Column(name = "mother_occupation", length = 120)
    private String motherOccupation;

    @Column(name = "guardian_name", length = 150)
    private String guardianName;

    @Column(name = "parent_mobile_number", length = 20)
    private String parentMobileNumber;

    @Column(name = "annual_income", precision = 14, scale = 2)
    private BigDecimal annualIncome;

    @Column(name = "income_certificate_number", length = 80)
    private String incomeCertificateNumber;

    @Column(name = "ration_card_number", length = 80)
    private String rationCardNumber;

    @Column(name = "bank_name", length = 120)
    private String bankName;

    @Column(name = "bank_branch", length = 120)
    private String bankBranch;

    @Column(name = "account_number_masked", length = 30)
    private String accountNumberMasked;

    @Column(name = "ifsc_code", length = 20)
    private String ifscCode;

    @Column(name = "account_type", length = 30)
    private String accountType;

    @Column(name = "account_holder_name", length = 150)
    private String accountHolderName;

    @Column(name = "education_level", length = 60)
    private String educationLevel;

    @Column(name = "college_name", length = 200)
    private String collegeName;

    @Column(name = "course_name", length = 120)
    private String courseName;

    @Column(length = 120)
    private String department;

    @Column(name = "year_of_joining")
    private Integer yearOfJoining;

    @Column(name = "current_year", length = 30)
    private String currentYear;

    @Column(name = "date_of_admission")
    private LocalDate dateOfAdmission;

    @Column(name = "registration_number", length = 80)
    private String registrationNumber;

    @Column(name = "admission_type", length = 60)
    private String admissionType;

    @Column(name = "study_mode", length = 40)
    private String studyMode;

    @Column(name = "lateral_entry", nullable = false)
    private boolean lateralEntry = false;

    @Column(name = "residency_type", length = 40)
    private String residencyType;

    @Column(name = "previous_schools", columnDefinition = "TEXT")
    private String previousSchools;

    @Column(precision = 5, scale = 2)
    private BigDecimal percentage;

    @Column(name = "grading_system", nullable = false, length = 20)
    private String gradingSystem = "PERCENTAGE";

    @Column(precision = 4, scale = 2)
    private BigDecimal cgpa;

    @Column(name = "minority_status", nullable = false)
    private boolean minorityStatus = false;

    @Column(name = "rural_area", nullable = false)
    private boolean ruralArea = false;

    @Column(name = "institution_type", length = 40)
    private String institutionType;

    @Column(name = "ready_documents", columnDefinition = "TEXT")
    private String readyDocuments;

    @Column(name = "preferred_language", nullable = false, length = 10)
    private String preferredLanguage = "en";

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @PrePersist
    @PreUpdate
    public void onSave() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getNameAsPerAadhaar() { return nameAsPerAadhaar; }
    public void setNameAsPerAadhaar(String nameAsPerAadhaar) { this.nameAsPerAadhaar = nameAsPerAadhaar; }
    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }
    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }
    public String getReligion() { return religion; }
    public void setReligion(String religion) { this.religion = religion; }
    public String getCommunity() { return community; }
    public void setCommunity(String community) { this.community = community; }
    public String getCaste() { return caste; }
    public void setCaste(String caste) { this.caste = caste; }
    public String getCommunityCertificateNumber() { return communityCertificateNumber; }
    public void setCommunityCertificateNumber(String communityCertificateNumber) { this.communityCertificateNumber = communityCertificateNumber; }
    public String getAadhaarLast4() { return aadhaarLast4; }
    public void setAadhaarLast4(String aadhaarLast4) { this.aadhaarLast4 = aadhaarLast4; }
    public String getEmisNumber() { return emisNumber; }
    public void setEmisNumber(String emisNumber) { this.emisNumber = emisNumber; }
    public boolean isFirstGraduate() { return firstGraduate; }
    public void setFirstGraduate(boolean firstGraduate) { this.firstGraduate = firstGraduate; }
    public String getDisabilityStatus() { return disabilityStatus; }
    public void setDisabilityStatus(String disabilityStatus) { this.disabilityStatus = disabilityStatus; }
    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }
    public String getPermanentAddress() { return permanentAddress; }
    public void setPermanentAddress(String permanentAddress) { this.permanentAddress = permanentAddress; }
    public String getCommunicationAddress() { return communicationAddress; }
    public void setCommunicationAddress(String communicationAddress) { this.communicationAddress = communicationAddress; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getTaluk() { return taluk; }
    public void setTaluk(String taluk) { this.taluk = taluk; }
    public String getVillage() { return village; }
    public void setVillage(String village) { this.village = village; }
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public String getFatherName() { return fatherName; }
    public void setFatherName(String fatherName) { this.fatherName = fatherName; }
    public String getFatherOccupation() { return fatherOccupation; }
    public void setFatherOccupation(String fatherOccupation) { this.fatherOccupation = fatherOccupation; }
    public String getMotherName() { return motherName; }
    public void setMotherName(String motherName) { this.motherName = motherName; }
    public String getMotherOccupation() { return motherOccupation; }
    public void setMotherOccupation(String motherOccupation) { this.motherOccupation = motherOccupation; }
    public String getGuardianName() { return guardianName; }
    public void setGuardianName(String guardianName) { this.guardianName = guardianName; }
    public String getParentMobileNumber() { return parentMobileNumber; }
    public void setParentMobileNumber(String parentMobileNumber) { this.parentMobileNumber = parentMobileNumber; }
    public BigDecimal getAnnualIncome() { return annualIncome; }
    public void setAnnualIncome(BigDecimal annualIncome) { this.annualIncome = annualIncome; }
    public String getIncomeCertificateNumber() { return incomeCertificateNumber; }
    public void setIncomeCertificateNumber(String incomeCertificateNumber) { this.incomeCertificateNumber = incomeCertificateNumber; }
    public String getRationCardNumber() { return rationCardNumber; }
    public void setRationCardNumber(String rationCardNumber) { this.rationCardNumber = rationCardNumber; }
    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }
    public String getBankBranch() { return bankBranch; }
    public void setBankBranch(String bankBranch) { this.bankBranch = bankBranch; }
    public String getAccountNumberMasked() { return accountNumberMasked; }
    public void setAccountNumberMasked(String accountNumberMasked) { this.accountNumberMasked = accountNumberMasked; }
    public String getIfscCode() { return ifscCode; }
    public void setIfscCode(String ifscCode) { this.ifscCode = ifscCode; }
    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }
    public String getAccountHolderName() { return accountHolderName; }
    public void setAccountHolderName(String accountHolderName) { this.accountHolderName = accountHolderName; }
    public String getEducationLevel() { return educationLevel; }
    public void setEducationLevel(String educationLevel) { this.educationLevel = educationLevel; }
    public String getCollegeName() { return collegeName; }
    public void setCollegeName(String collegeName) { this.collegeName = collegeName; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public Integer getYearOfJoining() { return yearOfJoining; }
    public void setYearOfJoining(Integer yearOfJoining) { this.yearOfJoining = yearOfJoining; }
    public String getCurrentYear() { return currentYear; }
    public void setCurrentYear(String currentYear) { this.currentYear = currentYear; }
    public LocalDate getDateOfAdmission() { return dateOfAdmission; }
    public void setDateOfAdmission(LocalDate dateOfAdmission) { this.dateOfAdmission = dateOfAdmission; }
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public String getAdmissionType() { return admissionType; }
    public void setAdmissionType(String admissionType) { this.admissionType = admissionType; }
    public String getStudyMode() { return studyMode; }
    public void setStudyMode(String studyMode) { this.studyMode = studyMode; }
    public boolean isLateralEntry() { return lateralEntry; }
    public void setLateralEntry(boolean lateralEntry) { this.lateralEntry = lateralEntry; }
    public String getResidencyType() { return residencyType; }
    public void setResidencyType(String residencyType) { this.residencyType = residencyType; }
    public String getPreviousSchools() { return previousSchools; }
    public void setPreviousSchools(String previousSchools) { this.previousSchools = previousSchools; }
    public BigDecimal getPercentage() { return percentage; }
    public void setPercentage(BigDecimal percentage) { this.percentage = percentage; }
    public String getGradingSystem() { return gradingSystem; }
    public void setGradingSystem(String gradingSystem) { this.gradingSystem = gradingSystem; }
    public BigDecimal getCgpa() { return cgpa; }
    public void setCgpa(BigDecimal cgpa) { this.cgpa = cgpa; }
    public boolean isMinorityStatus() { return minorityStatus; }
    public void setMinorityStatus(boolean minorityStatus) { this.minorityStatus = minorityStatus; }
    public boolean isRuralArea() { return ruralArea; }
    public void setRuralArea(boolean ruralArea) { this.ruralArea = ruralArea; }
    public String getInstitutionType() { return institutionType; }
    public void setInstitutionType(String institutionType) { this.institutionType = institutionType; }
    public String getReadyDocuments() { return readyDocuments; }
    public void setReadyDocuments(String readyDocuments) { this.readyDocuments = readyDocuments; }
    public String getPreferredLanguage() { return preferredLanguage; }
    public void setPreferredLanguage(String preferredLanguage) { this.preferredLanguage = preferredLanguage; }
    public Instant getUpdatedAt() { return updatedAt; }
}
