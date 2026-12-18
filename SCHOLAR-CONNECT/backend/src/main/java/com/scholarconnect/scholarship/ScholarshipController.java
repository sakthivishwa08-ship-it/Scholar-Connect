package com.scholarconnect.scholarship;

import com.scholarconnect.discovery.ScholarshipSource;
import com.scholarconnect.discovery.ScholarshipSourceRepository;
import com.scholarconnect.recommendation.ApplicationRepository;
import com.scholarconnect.user.User;
import com.scholarconnect.user.UserRepository;
import com.scholarconnect.user.UserRole;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/scholarships")
public class ScholarshipController {

    private final ScholarshipService scholarshipService;
    private final ScholarshipRepository scholarshipRepository;
    private final ScholarshipSourceRepository sourceRepository;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;

    public ScholarshipController(
            ScholarshipService scholarshipService,
            ScholarshipRepository scholarshipRepository,
            ScholarshipSourceRepository sourceRepository,
            UserRepository userRepository,
            ApplicationRepository applicationRepository) {
        this.scholarshipService = scholarshipService;
        this.scholarshipRepository = scholarshipRepository;
        this.sourceRepository = sourceRepository;
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
    }

    @GetMapping("/external-portals")
    public List<ExternalPortalView> externalPortals() {
        List<ScholarshipSource> sources = sourceRepository.findByActiveTrue();
        return sources.stream().map(s -> {
            String url = s.getOfficialWebsiteUrl() != null ? s.getOfficialWebsiteUrl() : s.getSourceUrl();
            String sourceLabel = s.getProviderType() == ProviderType.THIRD_PARTY
                    ? "External Discovery Portal"
                    : s.getProviderType() == ProviderType.INSTITUTION ? "University / Institution" : "Government";
            String desc = switch (url) {
                case "https://scholarships.gov.in/" -> "Central Government portal for Central Sector, AICTE, UGC, and State scholarship schemes across India.";
                case "https://www.tnesevai.tn.gov.in/" -> "Official Tamil Nadu e-District citizen portal for income, community, and scholarship services.";
                case "https://www.tn.gov.in/department/12" -> "Tamil Nadu Adi Dravidar and Tribal Welfare Department scholarship & hostel welfare programmes.";
                case "https://www.ugc.gov.in/" -> "University Grants Commission national fellowships and postgraduate/undergraduate scholarship schemes.";
                case "https://www.aicte-india.org/" -> "AICTE Pragati, Saksham, Swanath and technical education scholarship programmes.";
                case "https://ncert.nic.in/" -> "National Council for Educational Research and Training scholarship and talent search programmes.";
                case "https://www.buddy4study.com/" -> "External scholarship discovery aggregator listing private, corporate CSR, and foundation scholarships.";
                default -> "Verified external scholarship portal.";
            };
            String stateScope = url.contains("tnesevai") || url.contains("tn.gov.in") ? "Tamil Nadu" : "All India";
            String eduLevel = url.contains("ncert") ? "School / Undergraduate" : "Undergraduate / Postgraduate";
            return new ExternalPortalView(
                    s.getId(),
                    s.getName(),
                    s.getName(),
                    desc,
                    url,
                    s.getProviderType(),
                    sourceLabel,
                    stateScope,
                    eduLevel,
                    s.getLastRetrievedAt() != null ? s.getLastRetrievedAt() : Instant.now()
            );
        }).toList();
    }

    public record ExternalPortalView(
            Long id,
            String name,
            String organisation,
            String description,
            String officialWebsiteUrl,
            ProviderType providerType,
            String sourceTypeLabel,
            String stateScope,
            String educationLevel,
            Instant lastVerifiedAt
    ) {}

    @GetMapping("/public-stats")
    public ScholarshipDtos.PublicStatsResponse publicStats() {
        long submitted = applicationRepository.findAll().stream()
                .filter(a -> !"DRAFT".equalsIgnoreCase(a.getStatus()))
                .count();
        long approved = applicationRepository.countByStatus("APPROVED");
        return new ScholarshipDtos.PublicStatsResponse(
                scholarshipRepository.countByPublishedTrueAndActiveTrueAndArchivedFalse(),
                userRepository.countByRole(UserRole.STUDENT),
                submitted,
                approved
        );
    }

    @GetMapping
    public List<ScholarshipDtos.ScholarshipView> list(
            @RequestParam(defaultValue = "en") String lang,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) LiveStatus status,
            @AuthenticationPrincipal UserDetails principal) {
        return scholarshipService.listPublished(lang, search, category, status, resolveUserId(principal));
    }

    @GetMapping("/highlights")
    public ScholarshipDtos.HighlightsResponse highlights(
            @RequestParam(defaultValue = "en") String lang,
            @AuthenticationPrincipal UserDetails principal) {
        return scholarshipService.getHighlights(lang, resolveUserId(principal));
    }

    @GetMapping("/{id}")
    public ScholarshipDtos.ScholarshipView getOne(
            @PathVariable Long id,
            @RequestParam(defaultValue = "en") String lang,
            @AuthenticationPrincipal UserDetails principal) {
        return scholarshipService.getById(id, lang, resolveUserId(principal));
    }

    @PostMapping("/{id}/favourite")
    public Map<String, Object> toggleFavourite(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails principal) {
        Long userId = resolveUserId(principal);
        boolean saved = scholarshipService.toggleFavourite(userId, id);
        return Map.of("scholarshipId", id, "favourite", saved);
    }

    @GetMapping("/favourites")
    public List<ScholarshipDtos.ScholarshipView> favourites(
            @RequestParam(defaultValue = "en") String lang,
            @AuthenticationPrincipal UserDetails principal) {
        return scholarshipService.listFavourites(resolveUserId(principal), lang);
    }

    private Long resolveUserId(UserDetails principal) {
        if (principal == null) {
            return null;
        }
        return userRepository.findByEmailIgnoreCase(principal.getUsername())
                .map(User::getId)
                .orElse(null);
    }
}
