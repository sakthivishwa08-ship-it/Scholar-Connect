package com.scholarconnect.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "students")
public class StudentProfile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;
    private String fullName;
    private LocalDate dateOfBirth;
    private String gender;
    private String communityCategory;
    private String nationality;
    private String mobileNumber;
    private String stateOfDomicile;
    private String district;

    private String educationLevel;
    private String collegeName;
    private String institutionType;
    private String degreeCourse;
    private String yearOfStudy;
    private String gradingSystem;
    private BigDecimal academicMarks;
    private BigDecimal maxCgpaScale;
    private String department;

    private BigDecimal annualFamilyIncome;
    private String nameAsPerAadhaar;
    private String bloodGroup;
    private String religion;
    private String caste;
    private String communityCertificateNumber;
    private String aadhaarNumber;
    private String emisNumber;
    private String firstGraduateStatus;
    private String disabilityStatus;
    @Column(length = 1000) private String permanentAddress;
    @Column(length = 1000) private String communicationAddress;
    private String taluk;
    private String village;
    private String pincode;
    private String fatherName;
    private String fatherOccupation;
    private String motherName;
    private String motherOccupation;
    private String guardianName;
    private String parentMobileNumber;
    private String incomeCertificateNumber;
    private String rationCardNumber;
    private String bankName;
    private String bankBranch;
    private String accountNumber;
    private String ifscCode;
    private String accountType;
    private String accountHolderName;
    private Integer yearOfJoining;
    private LocalDate dateOfAdmission;
    private String registrationNumber;
    private String admissionType;
    private String studyMode;
    private String lateralEntry;
    private String residencyType;
    @Column(length = 2000) private String previousSchools;

    @Column(length = 4000)
    private String documentsJson;
    private int profileCompletion;
    private LocalDateTime updatedAt;

    @PrePersist @PreUpdate
    void updateTimestamp() { updatedAt = LocalDateTime.now(); }

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getEmail(){return email;} public void setEmail(String email){this.email=email;}
    public String getFullName(){return fullName;} public void setFullName(String fullName){this.fullName=fullName;}
    public LocalDate getDateOfBirth(){return dateOfBirth;} public void setDateOfBirth(LocalDate dateOfBirth){this.dateOfBirth=dateOfBirth;}
    public String getGender(){return gender;} public void setGender(String gender){this.gender=gender;}
    public String getCommunityCategory(){return communityCategory;} public void setCommunityCategory(String communityCategory){this.communityCategory=communityCategory;}
    public String getNationality(){return nationality;} public void setNationality(String nationality){this.nationality=nationality;}
    public String getMobileNumber(){return mobileNumber;} public void setMobileNumber(String mobileNumber){this.mobileNumber=mobileNumber;}
    public String getStateOfDomicile(){return stateOfDomicile;} public void setStateOfDomicile(String stateOfDomicile){this.stateOfDomicile=stateOfDomicile;}
    public String getDistrict(){return district;} public void setDistrict(String district){this.district=district;}
    public String getEducationLevel(){return educationLevel;} public void setEducationLevel(String educationLevel){this.educationLevel=educationLevel;}
    public String getCollegeName(){return collegeName;} public void setCollegeName(String collegeName){this.collegeName=collegeName;}
    public String getInstitutionType(){return institutionType;} public void setInstitutionType(String institutionType){this.institutionType=institutionType;}
    public String getDegreeCourse(){return degreeCourse;} public void setDegreeCourse(String degreeCourse){this.degreeCourse=degreeCourse;}
    public String getYearOfStudy(){return yearOfStudy;} public void setYearOfStudy(String yearOfStudy){this.yearOfStudy=yearOfStudy;}
    public String getGradingSystem(){return gradingSystem;} public void setGradingSystem(String gradingSystem){this.gradingSystem=gradingSystem;}
    public BigDecimal getAcademicMarks(){return academicMarks;} public void setAcademicMarks(BigDecimal academicMarks){this.academicMarks=academicMarks;}
    public BigDecimal getMaxCgpaScale(){return maxCgpaScale;} public void setMaxCgpaScale(BigDecimal maxCgpaScale){this.maxCgpaScale=maxCgpaScale;}
    public String getDepartment(){return department;} public void setDepartment(String department){this.department=department;}
    public BigDecimal getAnnualFamilyIncome(){return annualFamilyIncome;} public void setAnnualFamilyIncome(BigDecimal annualFamilyIncome){this.annualFamilyIncome=annualFamilyIncome;}
    public String getNameAsPerAadhaar(){return nameAsPerAadhaar;} public void setNameAsPerAadhaar(String value){this.nameAsPerAadhaar=value;}
    public String getBloodGroup(){return bloodGroup;} public void setBloodGroup(String value){this.bloodGroup=value;}
    public String getReligion(){return religion;} public void setReligion(String value){this.religion=value;}
    public String getCaste(){return caste;} public void setCaste(String value){this.caste=value;}
    public String getCommunityCertificateNumber(){return communityCertificateNumber;} public void setCommunityCertificateNumber(String value){this.communityCertificateNumber=value;}
    public String getAadhaarNumber(){return aadhaarNumber;} public void setAadhaarNumber(String value){this.aadhaarNumber=value;}
    public String getEmisNumber(){return emisNumber;} public void setEmisNumber(String value){this.emisNumber=value;}
    public String getFirstGraduateStatus(){return firstGraduateStatus;} public void setFirstGraduateStatus(String value){this.firstGraduateStatus=value;}
    public String getDisabilityStatus(){return disabilityStatus;} public void setDisabilityStatus(String value){this.disabilityStatus=value;}
    public String getPermanentAddress(){return permanentAddress;} public void setPermanentAddress(String value){this.permanentAddress=value;}
    public String getCommunicationAddress(){return communicationAddress;} public void setCommunicationAddress(String value){this.communicationAddress=value;}
    public String getTaluk(){return taluk;} public void setTaluk(String value){this.taluk=value;}
    public String getVillage(){return village;} public void setVillage(String value){this.village=value;}
    public String getPincode(){return pincode;} public void setPincode(String value){this.pincode=value;}
    public String getFatherName(){return fatherName;} public void setFatherName(String value){this.fatherName=value;}
    public String getFatherOccupation(){return fatherOccupation;} public void setFatherOccupation(String value){this.fatherOccupation=value;}
    public String getMotherName(){return motherName;} public void setMotherName(String value){this.motherName=value;}
    public String getMotherOccupation(){return motherOccupation;} public void setMotherOccupation(String value){this.motherOccupation=value;}
    public String getGuardianName(){return guardianName;} public void setGuardianName(String value){this.guardianName=value;}
    public String getParentMobileNumber(){return parentMobileNumber;} public void setParentMobileNumber(String value){this.parentMobileNumber=value;}
    public String getIncomeCertificateNumber(){return incomeCertificateNumber;} public void setIncomeCertificateNumber(String value){this.incomeCertificateNumber=value;}
    public String getRationCardNumber(){return rationCardNumber;} public void setRationCardNumber(String value){this.rationCardNumber=value;}
    public String getBankName(){return bankName;} public void setBankName(String value){this.bankName=value;}
    public String getBankBranch(){return bankBranch;} public void setBankBranch(String value){this.bankBranch=value;}
    public String getAccountNumber(){return accountNumber;} public void setAccountNumber(String value){this.accountNumber=value;}
    public String getIfscCode(){return ifscCode;} public void setIfscCode(String value){this.ifscCode=value;}
    public String getAccountType(){return accountType;} public void setAccountType(String value){this.accountType=value;}
    public String getAccountHolderName(){return accountHolderName;} public void setAccountHolderName(String value){this.accountHolderName=value;}
    public Integer getYearOfJoining(){return yearOfJoining;} public void setYearOfJoining(Integer value){this.yearOfJoining=value;}
    public LocalDate getDateOfAdmission(){return dateOfAdmission;} public void setDateOfAdmission(LocalDate value){this.dateOfAdmission=value;}
    public String getRegistrationNumber(){return registrationNumber;} public void setRegistrationNumber(String value){this.registrationNumber=value;}
    public String getAdmissionType(){return admissionType;} public void setAdmissionType(String value){this.admissionType=value;}
    public String getStudyMode(){return studyMode;} public void setStudyMode(String value){this.studyMode=value;}
    public String getLateralEntry(){return lateralEntry;} public void setLateralEntry(String value){this.lateralEntry=value;}
    public String getResidencyType(){return residencyType;} public void setResidencyType(String value){this.residencyType=value;}
    public String getPreviousSchools(){return previousSchools;} public void setPreviousSchools(String value){this.previousSchools=value;}
    public String getDocumentsJson(){return documentsJson;} public void setDocumentsJson(String value){this.documentsJson=value;}
    public int getProfileCompletion(){return profileCompletion;} public void setProfileCompletion(int value){this.profileCompletion=value;}
}
