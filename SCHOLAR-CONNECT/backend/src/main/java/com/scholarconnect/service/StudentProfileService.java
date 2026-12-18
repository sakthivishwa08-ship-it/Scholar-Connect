package com.scholarconnect.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scholarconnect.dto.StudentProfileRequest;
import com.scholarconnect.entity.StudentProfile;
import com.scholarconnect.repository.StudentProfileRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Map;

@Service
public class StudentProfileService {
    private final StudentProfileRepository repository;
    private final ObjectMapper objectMapper;

    public StudentProfileService(StudentProfileRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    public StudentProfile get(String email) {
        return repository.findByEmail(email).orElse(null);
    }

    public StudentProfile save(String authenticatedEmail, StudentProfileRequest request) {
        validate(request);
        StudentProfile profile = repository.findByEmail(authenticatedEmail)
                .orElseGet(StudentProfile::new);

        profile.setEmail(authenticatedEmail);
        profile.setFullName(request.getFullName());
        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setGender(request.getGender());
        profile.setCommunityCategory(request.getCommunityCategory());
        profile.setNationality(request.getNationality());
        profile.setMobileNumber(request.getMobileNumber());
        profile.setStateOfDomicile(request.getStateOfDomicile());
        profile.setDistrict(request.getDistrict());
        profile.setEducationLevel(request.getEducationLevel());
        profile.setCollegeName(request.getCollegeName());
        profile.setInstitutionType(request.getInstitutionType());
        profile.setDegreeCourse(request.getDegreeCourse());
        profile.setYearOfStudy(request.getYearOfStudy());
        profile.setGradingSystem(request.getGradingSystem());
        profile.setAcademicMarks(request.getAcademicMarks());
        profile.setMaxCgpaScale(request.getMaxCgpaScale());
        profile.setDepartment(request.getDepartment());
        profile.setAnnualFamilyIncome(request.getAnnualFamilyIncome());

        profile.setNameAsPerAadhaar(request.getNameAsPerAadhaar());
        profile.setBloodGroup(request.getBloodGroup());
        profile.setReligion(request.getReligion());
        profile.setCaste(request.getCaste());
        profile.setCommunityCertificateNumber(request.getCommunityCertificateNumber());
        profile.setAadhaarNumber(request.getAadhaarNumber());
        profile.setEmisNumber(request.getEmisNumber());
        profile.setFirstGraduateStatus(request.getFirstGraduateStatus());
        profile.setDisabilityStatus(request.getDisabilityStatus());
        profile.setPermanentAddress(request.getPermanentAddress());
        profile.setCommunicationAddress(request.getCommunicationAddress());
        profile.setTaluk(request.getTaluk());
        profile.setVillage(request.getVillage());
        profile.setPincode(request.getPincode());
        profile.setFatherName(request.getFatherName());
        profile.setFatherOccupation(request.getFatherOccupation());
        profile.setMotherName(request.getMotherName());
        profile.setMotherOccupation(request.getMotherOccupation());
        profile.setGuardianName(request.getGuardianName());
        profile.setParentMobileNumber(request.getParentMobileNumber());
        profile.setIncomeCertificateNumber(request.getIncomeCertificateNumber());
        profile.setRationCardNumber(request.getRationCardNumber());
        profile.setBankName(request.getBankName());
        profile.setBankBranch(request.getBankBranch());
        profile.setAccountNumber(request.getAccountNumber());
        profile.setIfscCode(request.getIfscCode());
        profile.setAccountType(request.getAccountType());
        profile.setAccountHolderName(request.getAccountHolderName());
        profile.setYearOfJoining(request.getYearOfJoining());
        profile.setDateOfAdmission(request.getDateOfAdmission());
        profile.setRegistrationNumber(request.getRegistrationNumber());
        profile.setAdmissionType(request.getAdmissionType());
        profile.setStudyMode(request.getStudyMode());
        profile.setLateralEntry(request.getLateralEntry());
        profile.setResidencyType(request.getResidencyType());
        profile.setPreviousSchools(request.getPreviousSchools());

        try {
            if (request.getDocuments() != null) {
                profile.setDocumentsJson(objectMapper.writeValueAsString(request.getDocuments()));
            }
        } catch (Exception exception) {
            throw new IllegalArgumentException("Invalid document checklist");
        }

        profile.setProfileCompletion(calculateCompletion(profile));
        return repository.save(profile);
    }

    public Map<String, Boolean> documents(String email) {
        StudentProfile profile = get(email);
        if (profile == null || profile.getDocumentsJson() == null) return Map.of();
        try {
            return objectMapper.readValue(profile.getDocumentsJson(), Map.class);
        } catch (Exception exception) {
            return Map.of();
        }
    }

    public StudentProfile saveDocuments(String email, Map<String, Boolean> documents) {
        StudentProfile profile = repository.findByEmail(email).orElseGet(StudentProfile::new);
        profile.setEmail(email);
        try {
            profile.setDocumentsJson(objectMapper.writeValueAsString(documents));
        } catch (Exception exception) {
            throw new IllegalArgumentException("Invalid document checklist");
        }
        profile.setProfileCompletion(calculateCompletion(profile));
        return repository.save(profile);
    }

    private void validate(StudentProfileRequest request) {
        if (request.getDateOfBirth() == null || request.getDateOfBirth().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A valid date of birth is required");
        }
        if (!request.getMobileNumber().matches("^[6-9][0-9]{9}$")) {
            throw new IllegalArgumentException("Enter a valid 10-digit Indian mobile number");
        }
        if (request.getAcademicMarks() == null) {
            throw new IllegalArgumentException("Academic marks are required");
        }
        if ("Percentage".equalsIgnoreCase(request.getGradingSystem()) && request.getAcademicMarks().doubleValue() > 100) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100");
        }
        if ("CGPA".equalsIgnoreCase(request.getGradingSystem())) {
            double scale = request.getMaxCgpaScale() == null ? 10d : request.getMaxCgpaScale().doubleValue();
            if (scale <= 0 || request.getAcademicMarks().doubleValue() > scale) {
                throw new IllegalArgumentException("CGPA must be within the selected grading scale");
            }
        }
        if (request.getAnnualFamilyIncome() == null || request.getAnnualFamilyIncome().doubleValue() < 0) {
            throw new IllegalArgumentException("Annual family income must be a non-negative amount");
        }
    }

    public int calculateCompletion(StudentProfile profile) {
        int completed = 0;
        int total = 16;
        if (has(profile.getFullName())) completed++;
        if (profile.getDateOfBirth() != null) completed++;
        if (has(profile.getGender())) completed++;
        if (has(profile.getCommunityCategory())) completed++;
        if (has(profile.getNationality())) completed++;
        if (has(profile.getEmail())) completed++;
        if (has(profile.getMobileNumber())) completed++;
        if (has(profile.getStateOfDomicile())) completed++;
        if (has(profile.getDistrict())) completed++;
        if (has(profile.getEducationLevel())) completed++;
        if (has(profile.getCollegeName())) completed++;
        if (has(profile.getInstitutionType())) completed++;
        if (has(profile.getDegreeCourse())) completed++;
        if (has(profile.getYearOfStudy())) completed++;
        if (has(profile.getGradingSystem()) && profile.getAcademicMarks() != null) completed++;
        if (profile.getAnnualFamilyIncome() != null) completed++;
        return Math.round((completed * 100f) / total);
    }

    private boolean has(String value) { return value != null && !value.trim().isEmpty(); }
}
