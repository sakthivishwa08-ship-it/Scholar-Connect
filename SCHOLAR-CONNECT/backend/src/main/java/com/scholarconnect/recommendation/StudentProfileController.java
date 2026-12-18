package com.scholarconnect.recommendation;

import com.scholarconnect.common.ResourceNotFoundException;
import com.scholarconnect.common.SupportedLanguage;
import com.scholarconnect.notification.StudentNotificationPreferenceRepository;
import com.scholarconnect.user.StudentProfile;
import com.scholarconnect.user.StudentProfileRepository;
import com.scholarconnect.user.User;
import com.scholarconnect.user.UserRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentProfileController {

    private final UserRepository userRepository;
    private final StudentProfileRepository profileRepository;
    private final StudentNotificationPreferenceRepository preferenceRepository;

    public StudentProfileController(
            UserRepository userRepository,
            StudentProfileRepository profileRepository,
            StudentNotificationPreferenceRepository preferenceRepository) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.preferenceRepository = preferenceRepository;
    }

    @GetMapping("/profile")
    public StudentProfileDto getProfile(@AuthenticationPrincipal UserDetails principal) {
        User user = findUser(principal);
        StudentProfile p = profileRepository.findByUserId(user.getId()).orElseGet(() -> {
            StudentProfile created = new StudentProfile();
            created.setUser(user);
            created.setStudentName(user.getFullName());
            created.setPreferredLanguage(user.getPreferredLanguage());
            return profileRepository.save(created);
        });
        return toDto(user, p);
    }

    @PutMapping("/profile")
    @Transactional
    public StudentProfileDto updateProfile(
            @AuthenticationPrincipal UserDetails principal,
            @RequestBody StudentProfileDto dto) {
        User user = findUser(principal);
        StudentProfile p = profileRepository.findByUserId(user.getId()).orElseGet(() -> {
            StudentProfile created = new StudentProfile();
            created.setUser(user);
            return created;
        });

        p.setStudentName(dto.studentName());
        p.setNameAsPerAadhaar(dto.nameAsPerAadhaar());
        p.setDob(parseDate(dto.dob()));
        p.setGender(dto.gender());
        p.setBloodGroup(dto.bloodGroup());
        p.setNationality(dto.nationality());
        p.setReligion(dto.religion());
        p.setMinorityStatus("Yes".equalsIgnoreCase(dto.minorityStatus()) || Boolean.TRUE.equals(dto.minorityFlag()));
        p.setCommunity(dto.community());
        p.setCaste(dto.caste());
        p.setCommunityCertificateNumber(dto.communityCertificateNumber());
        p.setAadhaarLast4(maskLast4(dto.aadhaarLast4()));
        p.setEmisNumber(dto.emisNumber());
        p.setFirstGraduate("Yes".equalsIgnoreCase(dto.firstGraduate()) || Boolean.TRUE.equals(dto.firstGraduateFlag()));
        p.setDisabilityStatus(dto.disabilityStatus());
        p.setMobileNumber(dto.mobileNumber());
        p.setPermanentAddress(dto.permanentAddress());
        p.setCommunicationAddress(dto.communicationAddress());
        p.setState(dto.state());
        p.setDistrict(dto.district());
        p.setTaluk(dto.taluk());
        p.setVillage(dto.village());
        p.setRuralArea("Yes".equalsIgnoreCase(dto.ruralArea()) || Boolean.TRUE.equals(dto.ruralAreaFlag()));
        p.setPincode(dto.pincode());
        p.setFatherName(dto.fatherName());
        p.setFatherOccupation(dto.fatherOccupation());
        p.setMotherName(dto.motherName());
        p.setMotherOccupation(dto.motherOccupation());
        p.setGuardianName(dto.guardianName());
        p.setParentMobileNumber(dto.parentMobileNumber());
        p.setAnnualIncome(dto.annualIncome());
        p.setIncomeCertificateNumber(dto.incomeCertificateNumber());
        p.setRationCardNumber(dto.rationCardNumber());
        p.setBankName(dto.bankName());
        p.setBankBranch(dto.bankBranch());
        p.setAccountNumberMasked(maskAccount(dto.accountNumberMasked()));
        p.setIfscCode(dto.ifscCode());
        p.setAccountType(dto.accountType());
        p.setAccountHolderName(dto.accountHolderName());
        p.setEducationLevel(dto.educationLevel());
        p.setCollegeName(dto.collegeName());
        p.setInstitutionType(dto.institutionType());
        p.setCourseName(dto.courseName());
        p.setDepartment(dto.department());
        p.setYearOfJoining(dto.yearOfJoining());
        p.setCurrentYear(dto.currentYear());
        p.setDateOfAdmission(parseDate(dto.dateOfAdmission()));
        p.setRegistrationNumber(dto.registrationNumber());
        p.setAdmissionType(dto.admissionType());
        p.setStudyMode(dto.studyMode());
        p.setLateralEntry("Yes".equalsIgnoreCase(dto.lateralEntry()));
        p.setResidencyType(dto.residencyType());
        p.setPreviousSchools(dto.previousSchools());
        p.setPercentage(dto.percentage());
        p.setGradingSystem(dto.gradingSystem() != null && !dto.gradingSystem().isBlank() ? dto.gradingSystem().toUpperCase() : "PERCENTAGE");
        p.setCgpa(dto.cgpa());
        p.setReadyDocuments(dto.readyDocuments());
        if (dto.preferredLanguage() != null) {
            String lang = SupportedLanguage.normalize(dto.preferredLanguage());
            p.setPreferredLanguage(lang);
            user.setPreferredLanguage(lang);
            userRepository.save(user);
        }

        return toDto(user, profileRepository.save(p));
    }

    @PutMapping("/language")
    @Transactional
    public Map<String, String> updatePreferredLanguage(
            @AuthenticationPrincipal UserDetails principal,
            @RequestBody Map<String, String> body) {
        User user = findUser(principal);
        String lang = SupportedLanguage.normalize(body.get("preferredLanguage"));
        user.setPreferredLanguage(lang);
        userRepository.save(user);

        profileRepository.findByUserId(user.getId()).ifPresent(p -> {
            p.setPreferredLanguage(lang);
            profileRepository.save(p);
        });
        preferenceRepository.findByUserId(user.getId()).ifPresent(pref -> {
            pref.setPreferredLanguage(lang);
            preferenceRepository.save(pref);
        });
        return Map.of("preferredLanguage", lang);
    }

    private User findUser(UserDetails principal) {
        return userRepository.findByEmailIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private LocalDate parseDate(String raw) {
        if (raw == null || raw.isBlank()) return null;
        return LocalDate.parse(raw.trim());
    }

    private String maskLast4(String val) {
        if (val == null || val.isBlank()) return null;
        String digits = val.replaceAll("\\D", "");
        return digits.length() <= 4 ? digits : digits.substring(digits.length() - 4);
    }

    private String maskAccount(String val) {
        if (val == null || val.isBlank()) return null;
        String trimmed = val.trim();
        if (trimmed.length() <= 4) return trimmed;
        return "XXXX" + trimmed.substring(trimmed.length() - 4);
    }

    private StudentProfileDto toDto(User u, StudentProfile p) {
        return new StudentProfileDto(
                p.getStudentName(),
                p.getNameAsPerAadhaar(),
                p.getDob() != null ? p.getDob().toString() : "",
                p.getGender(),
                p.getBloodGroup(),
                p.getNationality(),
                p.getReligion(),
                p.isMinorityStatus() ? "Yes" : "No",
                p.isMinorityStatus(),
                p.getCommunity(),
                p.getCaste(),
                p.getCommunityCertificateNumber(),
                p.getAadhaarLast4(),
                p.getEmisNumber(),
                p.isFirstGraduate() ? "Yes" : "No",
                p.isFirstGraduate(),
                p.getDisabilityStatus(),
                p.getMobileNumber(),
                u.getEmail(),
                p.getPermanentAddress(),
                p.getCommunicationAddress(),
                p.getState(),
                p.getDistrict(),
                p.getTaluk(),
                p.getVillage(),
                p.isRuralArea() ? "Yes" : "No",
                p.isRuralArea(),
                p.getPincode(),
                p.getFatherName(),
                p.getFatherOccupation(),
                p.getMotherName(),
                p.getMotherOccupation(),
                p.getGuardianName(),
                p.getParentMobileNumber(),
                p.getAnnualIncome(),
                p.getIncomeCertificateNumber(),
                p.getRationCardNumber(),
                p.getBankName(),
                p.getBankBranch(),
                p.getAccountNumberMasked(),
                p.getIfscCode(),
                p.getAccountType(),
                p.getAccountHolderName(),
                p.getEducationLevel(),
                p.getCollegeName(),
                p.getInstitutionType(),
                p.getCourseName(),
                p.getDepartment(),
                p.getYearOfJoining(),
                p.getCurrentYear(),
                p.getDateOfAdmission() != null ? p.getDateOfAdmission().toString() : "",
                p.getRegistrationNumber(),
                p.getAdmissionType(),
                p.getStudyMode(),
                p.isLateralEntry() ? "Yes" : "No",
                p.getResidencyType(),
                p.getPreviousSchools(),
                p.getPercentage(),
                p.getGradingSystem(),
                p.getCgpa(),
                p.getReadyDocuments(),
                p.getPreferredLanguage()
        );
    }

    public record StudentProfileDto(
            String studentName, String nameAsPerAadhaar, String dob, String gender, String bloodGroup,
            String nationality, String religion, String minorityStatus, Boolean minorityFlag,
            String community, String caste, String communityCertificateNumber,
            String aadhaarLast4, String emisNumber, String firstGraduate, Boolean firstGraduateFlag, String disabilityStatus,
            String mobileNumber, String email, String permanentAddress, String communicationAddress,
            String state, String district, String taluk, String village, String ruralArea, Boolean ruralAreaFlag, String pincode,
            String fatherName, String fatherOccupation, String motherName, String motherOccupation,
            String guardianName, String parentMobileNumber, BigDecimal annualIncome,
            String incomeCertificateNumber, String rationCardNumber,
            String bankName, String bankBranch, String accountNumberMasked, String ifscCode,
            String accountType, String accountHolderName,
            String educationLevel, String collegeName, String institutionType, String courseName, String department,
            Integer yearOfJoining, String currentYear, String dateOfAdmission, String registrationNumber,
            String admissionType, String studyMode, String lateralEntry, String residencyType,
            String previousSchools, BigDecimal percentage, String gradingSystem, BigDecimal cgpa,
            String readyDocuments, String preferredLanguage
    ) {}
}
