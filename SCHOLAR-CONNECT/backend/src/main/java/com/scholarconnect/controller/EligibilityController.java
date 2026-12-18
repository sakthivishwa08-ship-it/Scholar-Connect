package com.scholarconnect.controller;

import com.scholarconnect.entity.StudentProfile;
import com.scholarconnect.repository.StudentProfileRepository;
import com.scholarconnect.service.EligibilityService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/eligibility")
@CrossOrigin(origins="*")
public class EligibilityController {
    private final EligibilityService eligibilityService;
    private final StudentProfileRepository profileRepository;

    public EligibilityController(EligibilityService eligibilityService, StudentProfileRepository profileRepository) {
        this.eligibilityService = eligibilityService;
        this.profileRepository = profileRepository;
    }

    @PostMapping("/check")
    public List<Map<String, Object>> check(@RequestHeader(value="X-Demo-Email", required=false) String email) {
        return eligibilityService.check(profileRepository.findByEmail(resolve(email)).orElse(null));
    }

    @GetMapping("/recommendations")
    public List<Map<String, Object>> recommendations(@RequestHeader(value="X-Demo-Email", required=false) String email) {
        return eligibilityService.check(profileRepository.findByEmail(resolve(email)).orElse(null)).stream()
                .filter(result -> "Eligible".equals(result.get("status")))
                .toList();
    }

    private String resolve(String email) {
        return email == null || email.isBlank() ? "demo.student@example.com" : email;
    }
}
