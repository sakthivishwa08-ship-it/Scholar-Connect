package com.scholarconnect.discovery;

import com.scholarconnect.common.ResourceNotFoundException;
import com.scholarconnect.common.UrlValidationService;
import com.scholarconnect.notification.EmailService;
import com.scholarconnect.scholarship.*;
import com.scholarconnect.user.User;
import com.scholarconnect.user.UserRepository;
import com.scholarconnect.user.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ScholarshipDiscoveryService {

    private static final Logger log = LoggerFactory.getLogger(ScholarshipDiscoveryService.class);

    private final ScholarshipSourceRepository sourceRepository;
    private final ScholarshipRepository scholarshipRepository;
    private final ScholarshipVerificationRepository verificationRepository;
    private final ScholarshipDiscoveryLogRepository logRepository;
    private final RobotsTxtService robotsTxtService;
    private final ScholarshipParser parser;
    private final UrlValidationService urlValidationService;
    private final ScholarshipStatusCalculator statusCalculator;
    private final UserRepository userRepository;
    private final EmailService emailService;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    @Value("${app.discovery.enabled:true}")
    private boolean discoveryEnabled;

    @Value("${app.discovery.user-agent:ScholarConnectBot/1.0}")
    private String userAgent;

    public ScholarshipDiscoveryService(
            ScholarshipSourceRepository sourceRepository,
            ScholarshipRepository scholarshipRepository,
            ScholarshipVerificationRepository verificationRepository,
            ScholarshipDiscoveryLogRepository logRepository,
            RobotsTxtService robotsTxtService,
            ScholarshipParser parser,
            UrlValidationService urlValidationService,
            ScholarshipStatusCalculator statusCalculator,
            UserRepository userRepository,
            EmailService emailService) {
        this.sourceRepository = sourceRepository;
        this.scholarshipRepository = scholarshipRepository;
        this.verificationRepository = verificationRepository;
        this.logRepository = logRepository;
        this.robotsTxtService = robotsTxtService;
        this.parser = parser;
        this.urlValidationService = urlValidationService;
        this.statusCalculator = statusCalculator;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    @Scheduled(cron = "${app.discovery.cron:0 0 */6 * * *}")
    public void scheduledRefreshAndDiscover() {
        refreshAllStatuses();
        if (discoveryEnabled) {
            runDiscoveryForAllActiveSources();
        }
    }

    @Transactional
    public int refreshAllStatuses() {
        LocalDate today = LocalDate.now();
        int changed = 0;
        for (Scholarship s : scholarshipRepository.findAll()) {
            boolean datesVerified = verificationRepository.findByScholarshipId(s.getId())
                    .map(v -> v.getVerificationStatus() == VerificationStatus.VERIFIED)
                    .orElse(false);
            LiveStatus next = statusCalculator.calculateStatus(
                    s.getApplicationStartDate(), s.getApplicationDeadline(), datesVerified, s.isActive(), today);
            if (s.getLiveStatus() != next) {
                s.setLiveStatus(next);
                scholarshipRepository.save(s);
                changed++;
            }
        }
        return changed;
    }

    public List<ScholarshipDiscoveryLog> runDiscoveryForAllActiveSources() {
        return sourceRepository.findByActiveTrue().stream()
                .map(this::discoverFromSource)
                .toList();
    }

    public ScholarshipDiscoveryLog discoverFromSource(ScholarshipSource source) {
        ScholarshipDiscoveryLog runLog = new ScholarshipDiscoveryLog();
        runLog.setSourceId(source.getId());
        runLog.setSourceName(source.getName());
        runLog.setStartedAt(Instant.now());
        runLog.setStatus("RUNNING");
        runLog = logRepository.save(runLog);

        try {
            String normalizedSourceUrl = urlValidationService.validateAndNormalizeHttpUrl(source.getSourceUrl());
            if (source.isRobotsRespected() && !robotsTxtService.isPathAllowed(normalizedSourceUrl)) {
                runLog.setStatus("SKIPPED_ROBOTS");
                runLog.setErrorMessage("Path disallowed by target site's robots.txt.");
                runLog.setCompletedAt(Instant.now());
                source.setLastStatus("SKIPPED_ROBOTS");
                source.setLastRetrievedAt(Instant.now());
                sourceRepository.save(source);
                return logRepository.save(runLog);
            }

            robotsTxtService.enforceRateLimit(normalizedSourceUrl, source.getRateLimitMs());

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(normalizedSourceUrl))
                    .timeout(Duration.ofSeconds(15))
                    .header("User-Agent", userAgent)
                    .header("Accept", "text/html,application/rss+xml,application/xml,application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("External source returned HTTP " + response.statusCode());
            }

            String contentType = response.headers().firstValue("Content-Type").orElse("");
            List<ScholarshipParser.DiscoveredScholarshipCandidate> candidates = parser.parse(response.body(), contentType, source);
            runLog.setRecordsFound(candidates.size());

            int created = 0;
            int updated = 0;
            int skipped = 0;
            for (ScholarshipParser.DiscoveredScholarshipCandidate candidate : candidates) {
                SaveOutcome outcome = upsertDiscoveredCandidate(candidate, source);
                if (outcome == SaveOutcome.CREATED) created++;
                else if (outcome == SaveOutcome.UPDATED) updated++;
                else skipped++;
            }

            runLog.setRecordsCreated(created);
            runLog.setRecordsUpdated(updated);
            runLog.setDuplicatesSkipped(skipped);
            runLog.setStatus("SUCCESS");
            runLog.setCompletedAt(Instant.now());

            source.setLastRetrievedAt(Instant.now());
            source.setLastStatus("SUCCESS");
            source.setLastError(null);
            sourceRepository.save(source);
        } catch (Exception ex) {
            log.warn("Discovery failed for source={}: {}", source.getName(), ex.getMessage());
            runLog.setStatus("FAILED");
            runLog.setErrorMessage(ex.getMessage());
            runLog.setCompletedAt(Instant.now());
            source.setLastRetrievedAt(Instant.now());
            source.setLastStatus("FAILED");
            source.setLastError(ex.getMessage());
            sourceRepository.save(source);
        }

        return logRepository.save(runLog);
    }

    @Transactional
    public SaveOutcome upsertDiscoveredCandidate(ScholarshipParser.DiscoveredScholarshipCandidate c, ScholarshipSource source) {
        String hash = ScholarshipService.computeHash(c.title(), c.providerName(), c.officialWebsiteUrl());
        Optional<Scholarship> existingOpt = scholarshipRepository.findByContentHash(hash);
        if (existingOpt.isEmpty() && c.officialWebsiteUrl() != null) {
            existingOpt = scholarshipRepository.findByOfficialWebsiteUrlAndTitleIgnoreCase(c.officialWebsiteUrl(), c.title());
        }

        if (existingOpt.isPresent()) {
            Scholarship existing = existingOpt.get();
            boolean changed = false;
            if (c.extractedDeadline() != null && !c.extractedDeadline().equals(existing.getApplicationDeadline())) {
                existing.setApplicationDeadline(c.extractedDeadline());
                changed = true;
            }
            if (c.description() != null && !c.description().equals(existing.getDescription())) {
                existing.setDescription(c.description());
                changed = true;
            }
            existing.setLastRetrievedAt(Instant.now());
            scholarshipRepository.save(existing);

            final boolean contentChanged = changed;
            verificationRepository.findByScholarshipId(existing.getId()).ifPresent(v -> {
                v.setLastRetrievedAt(Instant.now());
                if (contentChanged) {
                    v.setVerificationStatus(VerificationStatus.NEEDS_UPDATE);
                }
                verificationRepository.save(v);
            });
            return contentChanged ? SaveOutcome.UPDATED : SaveOutcome.DUPLICATE;
        }

        Scholarship s = new Scholarship();
        s.setTitle(c.title());
        s.setProviderName(c.providerName());
        s.setProviderType(c.providerType());
        s.setCategory(c.category());
        s.setAmountDisplay(c.amountDisplay());
        s.setDescription(c.description());
        s.setOfficialWebsiteUrl(c.officialWebsiteUrl());
        s.setApplicationPortalUrl(c.applicationPortalUrl());
        s.setSourceReferenceUrl(c.sourceReferenceUrl());
        s.setOfficialDomain(urlValidationService.isOfficialDomain(c.officialWebsiteUrl()));
        s.setSourceId(source.getId());
        s.setApplicationDeadline(c.extractedDeadline());
        s.setActive(true);
        // Unverified discovered scholarships stay in the Admin Verification Queue until approved
        s.setPublished(false);
        s.setExternallyDiscovered(true);
        s.setSample(false);
        s.setContentHash(hash);
        s.setLastRetrievedAt(Instant.now());
        s.setLiveStatus(statusCalculator.calculateStatus(null, c.extractedDeadline(), false, true, LocalDate.now()));
        s = scholarshipRepository.save(s);

        ScholarshipVerification verification = new ScholarshipVerification();
        verification.setScholarshipId(s.getId());
        verification.setVerificationStatus(VerificationStatus.PENDING);
        verification.setSourceWebsite(source.getName());
        verification.setOfficialProviderUrl(c.officialWebsiteUrl());
        verification.setReferenceArticleUrl(c.sourceReferenceUrl());
        verification.setOfficialDomainVerified(s.isOfficialDomain());
        verification.setLastRetrievedAt(Instant.now());
        verificationRepository.save(verification);

        return SaveOutcome.CREATED;
    }

    @Transactional
    public Scholarship verifyAndApprove(Long scholarshipId, VerificationStatus status, LocalDate verifiedStart, LocalDate verifiedDeadline, String notes, boolean publish, Long adminUserId) {
        Scholarship s = scholarshipRepository.findById(scholarshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Scholarship not found"));
        if (verifiedStart != null) s.setApplicationStartDate(verifiedStart);
        if (verifiedDeadline != null) s.setApplicationDeadline(verifiedDeadline);
        boolean datesVerified = status == VerificationStatus.VERIFIED && s.getApplicationDeadline() != null;
        s.setLiveStatus(statusCalculator.calculateStatus(s.getApplicationStartDate(), s.getApplicationDeadline(), datesVerified, s.isActive(), LocalDate.now()));
        s.setPublished(publish && status == VerificationStatus.VERIFIED);
        s = scholarshipRepository.save(s);

        ScholarshipVerification verification = verificationRepository.findByScholarshipId(scholarshipId)
                .orElseGet(() -> {
                    ScholarshipVerification v = new ScholarshipVerification();
                    v.setScholarshipId(scholarshipId);
                    return v;
                });
        verification.setVerificationStatus(status);
        verification.setVerificationNotes(urlValidationService.sanitizePlainText(notes));
        verification.setVerifiedByUserId(adminUserId);
        verification.setLastVerifiedAt(Instant.now());
        verificationRepository.save(verification);

        if (s.isPublished()) {
            List<User> students = userRepository.findByRoleAndActiveTrue(UserRole.STUDENT);
            emailService.sendBulkNewScholarshipAlerts(s, students);
        }
        return s;
    }

    public enum SaveOutcome {
        CREATED, UPDATED, DUPLICATE
    }
}
