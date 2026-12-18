package com.scholarconnect.recommendation;

import com.scholarconnect.common.ResourceNotFoundException;
import com.scholarconnect.user.StudentProfile;
import com.scholarconnect.user.StudentProfileRepository;
import com.scholarconnect.user.User;
import com.scholarconnect.user.UserRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api")
public class RecommendationController {

    private final UserRepository userRepository;
    private final StudentProfileRepository profileRepository;
    private final RecommendationService recommendationService;

    public RecommendationController(
            UserRepository userRepository,
            StudentProfileRepository profileRepository,
            RecommendationService recommendationService) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.recommendationService = recommendationService;
    }

    @GetMapping({"/recommendations", "/eligibility/recommendations"})
    public RecommendationService.RecommendationResponse recommendations(
            @RequestParam(defaultValue = "en") String lang,
            @AuthenticationPrincipal UserDetails principal) {
        User user = userRepository.findByEmailIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        StudentProfile profile = profileRepository.findByUserId(user.getId()).orElseGet(StudentProfile::new);
        return recommendationService.recommend(profile, user.getId(), lang);
    }

    @PostMapping("/eligibility/check")
    public RecommendationService.RecommendationResponse checkEligibility(
            @RequestParam(defaultValue = "en") String lang,
            @RequestBody(required = false) QuickEligibilityInput overrideInput,
            @AuthenticationPrincipal UserDetails principal) {
        User user = userRepository.findByEmailIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        StudentProfile profile = profileRepository.findByUserId(user.getId()).orElseGet(StudentProfile::new);
        if (overrideInput != null) {
            if (overrideInput.academicPercentage() != null) profile.setPercentage(overrideInput.academicPercentage());
            if (overrideInput.cgpa() != null) profile.setCgpa(overrideInput.cgpa());
            if (overrideInput.gradingSystem() != null) profile.setGradingSystem(overrideInput.gradingSystem());
            if (overrideInput.annualFamilyIncome() != null) profile.setAnnualIncome(overrideInput.annualFamilyIncome());
            if (overrideInput.communityCategory() != null) profile.setCommunity(overrideInput.communityCategory());
            if (overrideInput.course() != null) profile.setCourseName(overrideInput.course());
            if (overrideInput.state() != null) profile.setState(overrideInput.state());
            if (overrideInput.educationLevel() != null) profile.setEducationLevel(overrideInput.educationLevel());
            if (overrideInput.currentYear() != null) profile.setCurrentYear(overrideInput.currentYear());
            if (overrideInput.firstGraduate() != null) profile.setFirstGraduate(overrideInput.firstGraduate());
            if (overrideInput.gender() != null) profile.setGender(overrideInput.gender());
            if (overrideInput.minorityStatus() != null) profile.setMinorityStatus(overrideInput.minorityStatus());
            if (overrideInput.ruralArea() != null) profile.setRuralArea(overrideInput.ruralArea());
        }
        return recommendationService.recommend(profile, user.getId(), lang);
    }

    public record QuickEligibilityInput(
            BigDecimal academicPercentage,
            BigDecimal cgpa,
            String gradingSystem,
            BigDecimal annualFamilyIncome,
            String communityCategory,
            String course,
            String state,
            String educationLevel,
            String currentYear,
            Boolean firstGraduate,
            String gender,
            Boolean minorityStatus,
            Boolean ruralArea
    ) {}
}
