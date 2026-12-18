package com.scholarconnect.controller;

import com.scholarconnect.entity.Scholarship;
import com.scholarconnect.entity.StudentProfile;
import com.scholarconnect.repository.ScholarshipRepository;
import com.scholarconnect.repository.StudentProfileRepository;
import com.scholarconnect.service.EligibilityService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/scholarships")
@CrossOrigin(origins="*")
public class ScholarshipController {
    private final ScholarshipRepository repository;
    private final StudentProfileRepository profileRepository;
    private final EligibilityService eligibilityService;

    public ScholarshipController(ScholarshipRepository repository, StudentProfileRepository profileRepository, EligibilityService eligibilityService) {
        this.repository = repository;
        this.profileRepository = profileRepository;
        this.eligibilityService = eligibilityService;
    }

    @GetMapping
    public List<Scholarship> list(@RequestParam(required=false) String community,
                                  @RequestParam(required=false) BigDecimal maxIncome,
                                  @RequestParam(required=false) String educationLevel,
                                  @RequestParam(required=false) String course,
                                  @RequestParam(required=false) String department,
                                  @RequestParam(required=false) String yearOfStudy,
                                  @RequestParam(required=false) String state,
                                  @RequestParam(required=false) String institutionType,
                                  @RequestParam(required=false) String category,
                                  @RequestParam(required=false) String provider,
                                  @RequestParam(required=false) BigDecimal minAmount,
                                  @RequestParam(required=false) BigDecimal maxAmount,
                                  @RequestParam(required=false) BigDecimal minMarks,
                                  @RequestParam(required=false) String sort,
                                  @RequestParam(required=false) String search) {
        String query = search == null ? null : search.toLowerCase();
        return repository.findAll().stream()
                .filter(s -> Boolean.TRUE.equals(s.isPublished()) && Boolean.TRUE.equals(s.isActive()))
                .filter(s -> s.getDeadline()==null || !s.getDeadline().isBefore(java.time.LocalDate.now()))
                .filter(s -> query == null || s.getName().toLowerCase().contains(query) || (s.getProvider()!=null && s.getProvider().toLowerCase().contains(query)))
                .filter(s -> category == null || category.isBlank() || category.equalsIgnoreCase("All") || category.equalsIgnoreCase(s.getCategory()))
                .filter(s -> community == null || community.isBlank() || contains(s.getEligibleCommunities(), community, true))
                .filter(s -> maxIncome == null || s.getMaxFamilyIncome()==null || s.getMaxFamilyIncome().compareTo(maxIncome)<=0)
                .filter(s -> educationLevel == null || educationLevel.isBlank() || contains(s.getEligibleEducationLevels(), educationLevel, true))
                .filter(s -> course == null || course.isBlank() || contains(s.getEligibleCourses(), course, false))
                .filter(s -> department == null || department.isBlank() || contains(s.getDepartment(), department, false))
                .filter(s -> yearOfStudy == null || yearOfStudy.isBlank() || contains(s.getEligibleYears(), yearOfStudy, true))
                .filter(s -> state == null || state.isBlank() || contains(s.getEligibleStates(), state, true))
                .filter(s -> institutionType == null || institutionType.isBlank() || contains(s.getEligibleInstitutionTypes(), institutionType, true))
                .filter(s -> provider == null || provider.isBlank() || (s.getProvider()!=null && s.getProvider().toLowerCase().contains(provider.toLowerCase())))
                .filter(s -> minAmount == null || s.getAmount()==null || s.getAmount().compareTo(minAmount)>=0)
                .filter(s -> maxAmount == null || s.getAmount()==null || s.getAmount().compareTo(maxAmount)<=0)
                .filter(s -> minMarks == null || s.getMinAcademicMarks()==null || s.getMinAcademicMarks().compareTo(minMarks)>=0)
                .sorted((left,right) -> {
                    if ("amount-desc".equalsIgnoreCase(sort)) return right.getAmount().compareTo(left.getAmount());
                    if ("amount-asc".equalsIgnoreCase(sort)) return left.getAmount().compareTo(right.getAmount());
                    if ("deadline".equalsIgnoreCase(sort)) return left.getDeadline().compareTo(right.getDeadline());
                    return left.getName().compareToIgnoreCase(right.getName());
                })
                .toList();
    }

    @GetMapping("/matching")
    public List<Map<String, Object>> matching(@RequestHeader(value="X-Demo-Email", required=false) String email) {
        StudentProfile profile = profileRepository.findByEmail(resolve(email)).orElse(null);
        return eligibilityService.check(profile).stream()
                .filter(result -> "Eligible".equals(result.get("status")) || "More Information Required".equals(result.get("status")))
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Scholarship> details(@PathVariable Long id) {
        return repository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    private boolean contains(String configured, String value, boolean exact) {
        if (configured == null) return true;
        if (configured.equalsIgnoreCase("All") || configured.toLowerCase().contains("all")) return true;
        for (String item : configured.split("[,|]")) {
            if (exact ? item.trim().equalsIgnoreCase(value.trim()) : item.trim().toLowerCase().contains(value.trim().toLowerCase())) return true;
        }
        return false;
    }

    private String resolve(String email) {
        return email == null || email.isBlank() ? "demo.student@example.com" : email;
    }
}
