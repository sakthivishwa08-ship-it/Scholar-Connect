package com.scholarconnect.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scholarconnect.entity.SavedScholarship;
import com.scholarconnect.entity.Scholarship;
import com.scholarconnect.entity.ScholarshipApplication;
import com.scholarconnect.entity.StudentProfile;
import com.scholarconnect.repository.SavedScholarshipRepository;
import com.scholarconnect.repository.ScholarshipApplicationRepository;
import com.scholarconnect.repository.ScholarshipRepository;
import com.scholarconnect.repository.StudentProfileRepository;
import com.scholarconnect.service.EligibilityService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins="*")
public class ScholarshipActionController {
    private final SavedScholarshipRepository savedRepository;
    private final ScholarshipApplicationRepository applicationRepository;
    private final ScholarshipRepository scholarshipRepository;
    private final StudentProfileRepository profileRepository;
    private final EligibilityService eligibilityService;
    private final ObjectMapper objectMapper;

    public ScholarshipActionController(SavedScholarshipRepository savedRepository, ScholarshipApplicationRepository applicationRepository,
                                       ScholarshipRepository scholarshipRepository, StudentProfileRepository profileRepository,
                                       EligibilityService eligibilityService, ObjectMapper objectMapper) {
        this.savedRepository=savedRepository; this.applicationRepository=applicationRepository;
        this.scholarshipRepository=scholarshipRepository; this.profileRepository=profileRepository;
        this.eligibilityService=eligibilityService; this.objectMapper=objectMapper;
    }

    @PostMapping("/scholarships/{id}/bookmark")
    public ResponseEntity<SavedScholarship> bookmark(@PathVariable Long id, @RequestHeader(value="X-Demo-Email", required=false) String email) {
        String resolved=resolve(email);
        if(savedRepository.findByStudentEmailAndScholarshipId(resolved,id).isPresent()) return ResponseEntity.ok(savedRepository.findByStudentEmailAndScholarshipId(resolved,id).orElseThrow());
        SavedScholarship saved=new SavedScholarship(); saved.setStudentEmail(resolved); saved.setScholarshipId(id);
        return ResponseEntity.ok(savedRepository.save(saved));
    }

    @DeleteMapping("/scholarships/{id}/bookmark")
    public ResponseEntity<Void> removeBookmark(@PathVariable Long id, @RequestHeader(value="X-Demo-Email", required=false) String email) {
        savedRepository.findByStudentEmailAndScholarshipId(resolve(email),id).ifPresent(savedRepository::delete);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/scholarships/bookmarks")
    public List<Scholarship> bookmarks(@RequestHeader(value="X-Demo-Email", required=false) String email) {
        Set<Long> ids=new HashSet<>(savedRepository.findByStudentEmail(resolve(email)).stream().map(SavedScholarship::getScholarshipId).toList());
        return scholarshipRepository.findAll().stream().filter(s -> ids.contains(s.getId()) && Boolean.TRUE.equals(s.isPublished()) && Boolean.TRUE.equals(s.isActive())).toList();
    }

    @GetMapping("/applications")
    public List<ScholarshipApplication> applications(@RequestHeader(value="X-Demo-Email", required=false) String email) {
        return applicationRepository.findByStudentEmail(resolve(email));
    }

    @GetMapping("/applications/{id}")
    public ResponseEntity<ScholarshipApplication> application(@PathVariable Long id, @RequestHeader(value="X-Demo-Email", required=false) String email) {
        return applicationRepository.findById(id)
                .filter(application -> application.getStudentEmail().equals(resolve(email)))
                .map(ResponseEntity::ok).orElse(ResponseEntity.status(403).build());
    }

    @PostMapping("/applications")
    public ResponseEntity<?> submit(@RequestBody Map<String,Object> body, @RequestHeader(value="X-Demo-Email", required=false) String email) {
        String resolved=resolve(email);
        Long scholarshipId=Long.valueOf(String.valueOf(body.get("scholarshipId")));
        Scholarship scholarship=scholarshipRepository.findById(scholarshipId).orElse(null);
        if(scholarship==null) return ResponseEntity.badRequest().body(Map.of("message","Scholarship not found."));
        if(!Boolean.TRUE.equals(scholarship.isPublished()) || !Boolean.TRUE.equals(scholarship.isActive())) return ResponseEntity.badRequest().body(Map.of("message","This scholarship is not active."));
        if(scholarship.getDeadline()!=null && scholarship.getDeadline().isBefore(LocalDate.now())) return ResponseEntity.badRequest().body(Map.of("message","The application deadline has passed."));
        if(applicationRepository.findByStudentEmailAndScholarshipId(resolved,scholarshipId).isPresent()) return ResponseEntity.badRequest().body(Map.of("message","You have already applied for this scholarship."));
        StudentProfile profile=profileRepository.findByEmail(resolved).orElse(null);
        Map<String,Object> eligibility=eligibilityService.evaluate(profile,scholarship);
        if(!"Eligible".equals(eligibility.get("status"))) return ResponseEntity.badRequest().body(Map.of("message","Profile is not eligible for this scholarship.","eligibility",eligibility));
        try {
            ScholarshipApplication application=new ScholarshipApplication(); application.setStudentEmail(resolved); application.setScholarshipId(scholarshipId);
            application.setSubmittedDataJson(objectMapper.writeValueAsString(body));
            return ResponseEntity.ok(applicationRepository.save(application));
        } catch(Exception exception) { return ResponseEntity.badRequest().body(Map.of("message","Unable to save application.")); }
    }

    private String resolve(String email){ return email==null||email.isBlank()?"demo.student@example.com":email; }
}
