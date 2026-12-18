package com.scholarconnect.service;

import com.scholarconnect.entity.Scholarship;
import com.scholarconnect.entity.StudentProfile;
import com.scholarconnect.repository.ScholarshipRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class EligibilityService {
    private final ScholarshipRepository scholarshipRepository;

    public EligibilityService(ScholarshipRepository scholarshipRepository) {
        this.scholarshipRepository = scholarshipRepository;
    }

    public List<Map<String, Object>> check(StudentProfile profile) {
        if (profile == null) return List.of();
        List<Map<String, Object>> results = new ArrayList<>();
        for (Scholarship scholarship : scholarshipRepository.findAll()) {
            if (scholarship.getStatus() != null && !"Active".equalsIgnoreCase(scholarship.getStatus())) continue;
            if (!Boolean.TRUE.equals(scholarship.isPublished()) || !Boolean.TRUE.equals(scholarship.isActive())) continue;
            results.add(evaluate(profile, scholarship));
        }
        return results;
    }

    public Map<String, Object> evaluate(StudentProfile profile, Scholarship scholarship) {
        Map<String, String> breakdown = new LinkedHashMap<>();
        List<String> reasons = new ArrayList<>();
        boolean missing = false;

        if (profile.getAnnualFamilyIncome() == null) {
            breakdown.put("Income", "More Information Required"); missing = true;
        } else if (scholarship.getMaxFamilyIncome() == null) {
            breakdown.put("Income", "Passed"); reasons.add("No income limit is configured for this scholarship.");
        } else {
            boolean passed = profile.getAnnualFamilyIncome().compareTo(scholarship.getMaxFamilyIncome()) <= 0;
            breakdown.put("Income", passed ? "Passed" : "Failed");
            reasons.add(passed
                    ? "Eligible because annual income ₹" + format(profile.getAnnualFamilyIncome()) + " is within the ₹" + format(scholarship.getMaxFamilyIncome()) + " limit."
                    : "Not eligible because annual income ₹" + format(profile.getAnnualFamilyIncome()) + " exceeds the ₹" + format(scholarship.getMaxFamilyIncome()) + " limit.");
        }

        if (!has(profile.getCommunityCategory())) {
            breakdown.put("Community", "More Information Required"); missing = true;
        } else {
            boolean passed = matches(scholarship.getEligibleCommunities(), profile.getCommunityCategory());
            breakdown.put("Community", passed ? "Passed" : "Failed");
            reasons.add(passed
                    ? "Community category " + profile.getCommunityCategory() + " is accepted."
                    : "Community category " + profile.getCommunityCategory() + " is not in the configured eligible categories.");
        }

        if (profile.getAcademicMarks() == null || !has(profile.getGradingSystem())) {
            breakdown.put("Academic Marks", "More Information Required"); missing = true;
        } else if ("CGPA".equalsIgnoreCase(profile.getGradingSystem())
                && (scholarship.getAcceptedGradingSystem() == null
                    || !scholarship.getAcceptedGradingSystem().toLowerCase().contains("cgpa")
                    || scholarship.getCgpaConversionRule() == null)) {
            breakdown.put("Academic Marks", "More Information Required"); missing = true;
            reasons.add("Additional grading conversion information is required to compare CGPA with this scholarship.");
        } else if (scholarship.getMinAcademicMarks() == null) {
            breakdown.put("Academic Marks", "Passed"); reasons.add("No minimum academic requirement is configured.");
        } else {
            BigDecimal studentPercentage = academicPercentage(profile);
            boolean passed = studentPercentage.compareTo(scholarship.getMinAcademicMarks()) >= 0;
            breakdown.put("Academic Marks", passed ? "Passed" : "Failed");
            reasons.add(passed
                    ? "Academic marks meet the minimum requirement of " + format(scholarship.getMinAcademicMarks()) + "%."
                    : "Not eligible because the minimum is " + format(scholarship.getMinAcademicMarks()) + "%, while the saved student marks equal " + format(studentPercentage) + "%.");
        }

        breakdown.put("Course", checkRequirement(scholarship.getEligibleCourses(), profile.getDegreeCourse(), "Course", reasons, missing));
        breakdown.put("Department", checkRequirement(scholarship.getDepartment(), profile.getDepartment(), "department", reasons, missing));
        breakdown.put("Education Level", checkRequirement(scholarship.getEligibleEducationLevels(), profile.getEducationLevel(), "education level", reasons, missing));
        breakdown.put("Year of Study", checkRequirement(scholarship.getEligibleYears(), profile.getYearOfStudy(), "year of study", reasons, missing));
        breakdown.put("Institution Type", checkRequirement(scholarship.getEligibleInstitutionTypes(), profile.getInstitutionType(), "institution type", reasons, missing));
        breakdown.put("State", checkRequirement(scholarship.getEligibleStates(), profile.getStateOfDomicile(), "state", reasons, missing));

        if (breakdown.values().stream().anyMatch("More Information Required"::equals)) missing = true;
        boolean allPassed = breakdown.values().stream().allMatch("Passed"::equals);
        String status = missing ? "More Information Required" : allPassed ? "Eligible" : "Not Eligible";

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("scholarshipId", scholarship.getId());
        result.put("scholarshipName", scholarship.getName());
        result.put("provider", scholarship.getProvider());
        result.put("amount", scholarship.getAmount());
        result.put("maximumFamilyIncome", scholarship.getMaxFamilyIncome());
        result.put("studentFamilyIncome", profile.getAnnualFamilyIncome());
        result.put("communityRequirement", scholarship.getEligibleCommunities());
        result.put("academicRequirement", scholarship.getMinAcademicMarks());
        result.put("actualStudentMarks", profile.getAcademicMarks());
        result.put("gradingSystem", profile.getGradingSystem());
        result.put("courseRequirement", scholarship.getEligibleCourses());
        result.put("deadline", scholarship.getDeadline());
        result.put("status", status);
        result.put("breakdown", breakdown);
        result.put("reasons", reasons);
        return result;
    }

    private String checkRequirement(String configured, String actual, String label, List<String> reasons, boolean missing) {
        if (!has(configured) || "All".equalsIgnoreCase(configured) || "All India".equalsIgnoreCase(configured)) {
            return "Passed";
        }
        if (!has(actual)) return "More Information Required";
        boolean passed = matches(configured, actual);
        if (!passed) reasons.add("Not eligible because the required " + label + " is not in the saved profile.");
        return passed ? "Passed" : "Failed";
    }

    private boolean matches(String configured, String actual) {
        if (!has(configured) || "All".equalsIgnoreCase(configured) || "All Communities".equalsIgnoreCase(configured) || "All India".equalsIgnoreCase(configured)) return true;
        if (!has(actual)) return false;
        for (String value : configured.split("[,|]")) {
            if (value.trim().equalsIgnoreCase(actual.trim())) return true;
        }
        return false;
    }

    private BigDecimal academicPercentage(StudentProfile profile) {
        if ("CGPA".equalsIgnoreCase(profile.getGradingSystem())) {
            // Documented 10-point institutional conversion used by the demo: CGPA × 10.
            return profile.getAcademicMarks().multiply(BigDecimal.TEN);
        }
        return profile.getAcademicMarks();
    }

    private boolean has(String value) { return value != null && !value.trim().isEmpty(); }

    private String format(BigDecimal value) {
        return value == null ? "0" : value.stripTrailingZeros().toPlainString();
    }
}
