package com.scholarconnect.discovery;

import com.scholarconnect.common.ResourceNotFoundException;
import com.scholarconnect.common.UrlValidationService;
import com.scholarconnect.scholarship.ProviderType;
import com.scholarconnect.scholarship.Scholarship;
import com.scholarconnect.scholarship.ScholarshipDtos;
import com.scholarconnect.scholarship.ScholarshipRepository;
import com.scholarconnect.scholarship.ScholarshipService;
import com.scholarconnect.user.User;
import com.scholarconnect.user.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/discovery")
public class DiscoveryController {

    private final ScholarshipSourceRepository sourceRepository;
    private final ScholarshipDiscoveryLogRepository logRepository;
    private final ScholarshipVerificationRepository verificationRepository;
    private final ScholarshipRepository scholarshipRepository;
    private final ScholarshipDiscoveryService discoveryService;
    private final ScholarshipService scholarshipService;
    private final UrlValidationService urlValidationService;
    private final UserRepository userRepository;

    public DiscoveryController(
            ScholarshipSourceRepository sourceRepository,
            ScholarshipDiscoveryLogRepository logRepository,
            ScholarshipVerificationRepository verificationRepository,
            ScholarshipRepository scholarshipRepository,
            ScholarshipDiscoveryService discoveryService,
            ScholarshipService scholarshipService,
            UrlValidationService urlValidationService,
            UserRepository userRepository) {
        this.sourceRepository = sourceRepository;
        this.logRepository = logRepository;
        this.verificationRepository = verificationRepository;
        this.scholarshipRepository = scholarshipRepository;
        this.discoveryService = discoveryService;
        this.scholarshipService = scholarshipService;
        this.urlValidationService = urlValidationService;
        this.userRepository = userRepository;
    }

    @GetMapping("/sources")
    public List<ScholarshipSource> listSources() {
        return sourceRepository.findAll();
    }

    @PostMapping("/sources")
    public ScholarshipSource createSource(@Valid @RequestBody SourceRequest request) {
        String sourceUrl = urlValidationService.validateAndNormalizeHttpUrl(request.sourceUrl());
        String officialUrl = urlValidationService.validateAndNormalizeHttpUrl(request.officialWebsiteUrl());
        ScholarshipSource source = new ScholarshipSource();
        source.setName(urlValidationService.sanitizePlainText(request.name()));
        source.setSourceType(request.sourceType() != null ? request.sourceType().toUpperCase() : "HTML");
        source.setSourceUrl(sourceUrl);
        source.setOfficialWebsiteUrl(officialUrl != null ? officialUrl : sourceUrl);
        source.setProviderType(request.providerType() != null ? request.providerType() : ProviderType.GOVERNMENT);
        source.setActive(request.active());
        source.setRobotsRespected(true);
        return sourceRepository.save(source);
    }

    @DeleteMapping("/sources/{sourceId}")
    public Map<String, Object> deleteSource(@PathVariable Long sourceId) {
        if (!sourceRepository.existsById(sourceId)) {
            throw new ResourceNotFoundException("Discovery source not found");
        }
        sourceRepository.deleteById(sourceId);
        return Map.of("deleted", true, "id", sourceId);
    }

    @PatchMapping("/sources/{sourceId}/toggle")
    public ScholarshipSource toggleSource(@PathVariable Long sourceId) {
        ScholarshipSource s = sourceRepository.findById(sourceId)
                .orElseThrow(() -> new ResourceNotFoundException("Discovery source not found"));
        s.setActive(!s.isActive());
        return sourceRepository.save(s);
    }

    @PostMapping("/run")
    public List<ScholarshipDiscoveryLog> runAll() {
        return discoveryService.runDiscoveryForAllActiveSources();
    }

    @PostMapping("/run/{sourceId}")
    public ScholarshipDiscoveryLog runOne(@PathVariable Long sourceId) {
        ScholarshipSource source = sourceRepository.findById(sourceId)
                .orElseThrow(() -> new ResourceNotFoundException("Discovery source not found"));
        return discoveryService.discoverFromSource(source);
    }

    @PostMapping("/refresh-statuses")
    public Map<String, Object> refreshStatuses() {
        int updated = discoveryService.refreshAllStatuses();
        return Map.of("statusesUpdated", updated);
    }

    @GetMapping("/logs")
    public List<ScholarshipDiscoveryLog> listLogs() {
        return logRepository.findTop30ByOrderByStartedAtDesc();
    }

    @GetMapping("/verification-queue")
    public List<ScholarshipDtos.ScholarshipView> verificationQueue(@RequestParam(defaultValue = "en") String lang) {
        List<Long> pendingIds = verificationRepository.findAll().stream()
                .filter(v -> v.getVerificationStatus() == VerificationStatus.PENDING || v.getVerificationStatus() == VerificationStatus.NEEDS_UPDATE)
                .map(ScholarshipVerification::getScholarshipId)
                .toList();
        if (pendingIds.isEmpty()) {
            return List.of();
        }
        return scholarshipService.toViews(scholarshipRepository.findAllById(pendingIds), lang, null);
    }

    @PostMapping("/verify/{scholarshipId}")
    public ScholarshipDtos.ScholarshipView verifyScholarship(
            @PathVariable Long scholarshipId,
            @RequestBody VerifyRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        Long adminId = userRepository.findByEmailIgnoreCase(principal.getUsername())
                .map(User::getId).orElse(null);
        Scholarship updated = discoveryService.verifyAndApprove(
                scholarshipId,
                request.status() != null ? request.status() : VerificationStatus.VERIFIED,
                request.verifiedStartDate(),
                request.verifiedDeadline(),
                request.notes(),
                request.publish(),
                adminId
        );
        return scholarshipService.getById(updated.getId(), "en", null);
    }

    public record SourceRequest(
            @NotBlank String name,
            String sourceType,
            @NotBlank String sourceUrl,
            String officialWebsiteUrl,
            ProviderType providerType,
            boolean active
    ) {}

    public record VerifyRequest(
            VerificationStatus status,
            LocalDate verifiedStartDate,
            LocalDate verifiedDeadline,
            String notes,
            boolean publish
    ) {}
}
