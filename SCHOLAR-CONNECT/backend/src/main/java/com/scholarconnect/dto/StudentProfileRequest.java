package com.scholarconnect.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public class StudentProfileRequest {
    @NotBlank private String fullName;
    @NotNull private LocalDate dateOfBirth;
    @NotBlank private String gender;
    @NotBlank private String communityCategory;
    @NotBlank private String nationality;
    @Email @NotBlank private String email;
    @Pattern(regexp="^[6-9][0-9]{9}$") @NotBlank private String mobileNumber;
    @NotBlank private String stateOfDomicile;
    @NotBlank private String district;
    @NotBlank private String educationLevel;
    @NotBlank private String collegeName;
    @NotBlank private String institutionType;
    @NotBlank private String degreeCourse;
    @NotBlank private String yearOfStudy;
    @NotBlank private String gradingSystem;
    @DecimalMin("0.0") private BigDecimal maxCgpaScale;
    private String department;
    @NotNull @DecimalMin("0.0") private BigDecimal academicMarks;
    @NotNull @DecimalMin("0.0") private BigDecimal annualFamilyIncome;

    private String nameAsPerAadhaar;
    private String bloodGroup;
    private String religion;
    private String caste;
    private String communityCertificateNumber;
    private String aadhaarNumber;
    private String emisNumber;
    private String firstGraduateStatus;
    private String disabilityStatus;
    private String permanentAddress;
    private String communicationAddress;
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
    private String previousSchools;
    private Map<String, Boolean> documents;

    public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
    public LocalDate getDateOfBirth(){return dateOfBirth;} public void setDateOfBirth(LocalDate v){dateOfBirth=v;}
    public String getGender(){return gender;} public void setGender(String v){gender=v;}
    public String getCommunityCategory(){return communityCategory;} public void setCommunityCategory(String v){communityCategory=v;}
    public String getNationality(){return nationality;} public void setNationality(String v){nationality=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getMobileNumber(){return mobileNumber;} public void setMobileNumber(String v){mobileNumber=v;}
    public String getStateOfDomicile(){return stateOfDomicile;} public void setStateOfDomicile(String v){stateOfDomicile=v;}
    public String getDistrict(){return district;} public void setDistrict(String v){district=v;}
    public String getEducationLevel(){return educationLevel;} public void setEducationLevel(String v){educationLevel=v;}
    public String getCollegeName(){return collegeName;} public void setCollegeName(String v){collegeName=v;}
    public String getInstitutionType(){return institutionType;} public void setInstitutionType(String v){institutionType=v;}
    public String getDegreeCourse(){return degreeCourse;} public void setDegreeCourse(String v){degreeCourse=v;}
    public String getYearOfStudy(){return yearOfStudy;} public void setYearOfStudy(String v){yearOfStudy=v;}
    public String getGradingSystem(){return gradingSystem;} public void setGradingSystem(String v){gradingSystem=v;}
    public BigDecimal getAcademicMarks(){return academicMarks;} public void setAcademicMarks(BigDecimal v){academicMarks=v;}
    public BigDecimal getMaxCgpaScale(){return maxCgpaScale;} public void setMaxCgpaScale(BigDecimal v){maxCgpaScale=v;}
    public String getDepartment(){return department;} public void setDepartment(String v){department=v;}
    public BigDecimal getAnnualFamilyIncome(){return annualFamilyIncome;} public void setAnnualFamilyIncome(BigDecimal v){annualFamilyIncome=v;}
    public String getNameAsPerAadhaar(){return nameAsPerAadhaar;} public void setNameAsPerAadhaar(String v){nameAsPerAadhaar=v;}
    public String getBloodGroup(){return bloodGroup;} public void setBloodGroup(String v){bloodGroup=v;}
    public String getReligion(){return religion;} public void setReligion(String v){religion=v;}
    public String getCaste(){return caste;} public void setCaste(String v){caste=v;}
    public String getCommunityCertificateNumber(){return communityCertificateNumber;} public void setCommunityCertificateNumber(String v){communityCertificateNumber=v;}
    public String getAadhaarNumber(){return aadhaarNumber;} public void setAadhaarNumber(String v){aadhaarNumber=v;}
    public String getEmisNumber(){return emisNumber;} public void setEmisNumber(String v){emisNumber=v;}
    public String getFirstGraduateStatus(){return firstGraduateStatus;} public void setFirstGraduateStatus(String v){firstGraduateStatus=v;}
    public String getDisabilityStatus(){return disabilityStatus;} public void setDisabilityStatus(String v){disabilityStatus=v;}
    public String getPermanentAddress(){return permanentAddress;} public void setPermanentAddress(String v){permanentAddress=v;}
    public String getCommunicationAddress(){return communicationAddress;} public void setCommunicationAddress(String v){communicationAddress=v;}
    public String getTaluk(){return taluk;} public void setTaluk(String v){taluk=v;}
    public String getVillage(){return village;} public void setVillage(String v){village=v;}
    public String getPincode(){return pincode;} public void setPincode(String v){pincode=v;}
    public String getFatherName(){return fatherName;} public void setFatherName(String v){fatherName=v;}
    public String getFatherOccupation(){return fatherOccupation;} public void setFatherOccupation(String v){fatherOccupation=v;}
    public String getMotherName(){return motherName;} public void setMotherName(String v){motherName=v;}
    public String getMotherOccupation(){return motherOccupation;} public void setMotherOccupation(String v){motherOccupation=v;}
    public String getGuardianName(){return guardianName;} public void setGuardianName(String v){guardianName=v;}
    public String getParentMobileNumber(){return parentMobileNumber;} public void setParentMobileNumber(String v){parentMobileNumber=v;}
    public String getIncomeCertificateNumber(){return incomeCertificateNumber;} public void setIncomeCertificateNumber(String v){incomeCertificateNumber=v;}
    public String getRationCardNumber(){return rationCardNumber;} public void setRationCardNumber(String v){rationCardNumber=v;}
    public String getBankName(){return bankName;} public void setBankName(String v){bankName=v;}
    public String getBankBranch(){return bankBranch;} public void setBankBranch(String v){bankBranch=v;}
    public String getAccountNumber(){return accountNumber;} public void setAccountNumber(String v){accountNumber=v;}
    public String getIfscCode(){return ifscCode;} public void setIfscCode(String v){ifscCode=v;}
    public String getAccountType(){return accountType;} public void setAccountType(String v){accountType=v;}
    public String getAccountHolderName(){return accountHolderName;} public void setAccountHolderName(String v){accountHolderName=v;}
    public Integer getYearOfJoining(){return yearOfJoining;} public void setYearOfJoining(Integer v){yearOfJoining=v;}
    public LocalDate getDateOfAdmission(){return dateOfAdmission;} public void setDateOfAdmission(LocalDate v){dateOfAdmission=v;}
    public String getRegistrationNumber(){return registrationNumber;} public void setRegistrationNumber(String v){registrationNumber=v;}
    public String getAdmissionType(){return admissionType;} public void setAdmissionType(String v){admissionType=v;}
    public String getStudyMode(){return studyMode;} public void setStudyMode(String v){studyMode=v;}
    public String getLateralEntry(){return lateralEntry;} public void setLateralEntry(String v){lateralEntry=v;}
    public String getResidencyType(){return residencyType;} public void setResidencyType(String v){residencyType=v;}
    public String getPreviousSchools(){return previousSchools;} public void setPreviousSchools(String v){previousSchools=v;}
    public Map<String, Boolean> getDocuments(){return documents;} public void setDocuments(Map<String, Boolean> v){documents=v;}
}
