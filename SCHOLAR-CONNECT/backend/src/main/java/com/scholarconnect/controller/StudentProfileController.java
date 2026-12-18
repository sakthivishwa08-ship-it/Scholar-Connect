package com.scholarconnect.controller;

import com.scholarconnect.dto.StudentProfileRequest;
import com.scholarconnect.entity.StudentProfile;
import com.scholarconnect.service.StudentProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins="*")
public class StudentProfileController {
    private final StudentProfileService service;

    public StudentProfileController(StudentProfileService service) { this.service = service; }

    @GetMapping("/profile")
    public ResponseEntity<StudentProfile> profile(@RequestHeader(value="X-Demo-Email", required=false) String email) {
        StudentProfile profile = service.get(resolve(email));
        return profile == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(profile);
    }

    @PutMapping("/profile")
    public ResponseEntity<StudentProfile> save(@RequestHeader(value="X-Demo-Email", required=false) String email,
                                               @Valid @RequestBody StudentProfileRequest request) {
        return ResponseEntity.ok(service.save(resolve(email), request));
    }

    @GetMapping("/profile/completion")
    public Map<String, Integer> completion(@RequestHeader(value="X-Demo-Email", required=false) String email) {
        StudentProfile profile = service.get(resolve(email));
        return Map.of("completion", profile == null ? 0 : profile.getProfileCompletion());
    }

    @PutMapping("/profile/documents")
    public ResponseEntity<StudentProfile> documents(@RequestHeader(value="X-Demo-Email", required=false) String email,
                                                    @RequestBody Map<String, Boolean> documents) {
        return ResponseEntity.ok(service.saveDocuments(resolve(email), documents));
    }

    @GetMapping("/profile/documents")
    public Map<String, Boolean> documents(@RequestHeader(value="X-Demo-Email", required=false) String email) {
        return service.documents(resolve(email));
    }

    private String resolve(String email) {
        return email == null || email.isBlank() ? "demo.student@example.com" : email;
    }
}
