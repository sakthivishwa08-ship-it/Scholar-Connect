package com.scholarconnect.feedback;

import com.scholarconnect.common.ResourceNotFoundException;
import com.scholarconnect.common.UrlValidationService;
import com.scholarconnect.notification.EmailService;
import com.scholarconnect.user.User;
import com.scholarconnect.user.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api")
public class FeedbackController {

    private final StudentFeedbackRepository feedbackRepository;
    private final UserRepository userRepository;
    private final UrlValidationService urlValidationService;
    private final EmailService emailService;

    public FeedbackController(
            StudentFeedbackRepository feedbackRepository,
            UserRepository userRepository,
            UrlValidationService urlValidationService,
            EmailService emailService) {
        this.feedbackRepository = feedbackRepository;
        this.userRepository = userRepository;
        this.urlValidationService = urlValidationService;
        this.emailService = emailService;
    }

    @PostMapping("/feedback")
    public FeedbackView submit(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody FeedbackSubmitRequest request) {
        User user = userRepository.findByEmailIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        StudentFeedback fb = new StudentFeedback();
        fb.setUserId(user.getId());
        fb.setCategory(urlValidationService.sanitizePlainText(request.category()));
        fb.setSubject(urlValidationService.sanitizePlainText(request.subject()));
        fb.setMessage(urlValidationService.sanitizePlainText(request.message()));
        fb.setRating(request.rating());
        fb.setStatus("NEW");
        fb = feedbackRepository.save(fb);
        return toView(fb, user);
    }

    @GetMapping("/feedback")
    public List<FeedbackView> listMine(@AuthenticationPrincipal UserDetails principal) {
        User user = userRepository.findByEmailIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return feedbackRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(fb -> toView(fb, user))
                .toList();
    }

    @GetMapping("/admin/feedback")
    public List<FeedbackView> listAllForAdmin(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "newest") String sort) {
        Comparator<StudentFeedback> comparator = "oldest".equalsIgnoreCase(sort)
                ? Comparator.comparing(StudentFeedback::getCreatedAt)
                : Comparator.comparing(StudentFeedback::getCreatedAt).reversed();

        return feedbackRepository.findAll().stream()
                .filter(f -> category == null || category.isBlank() || "ALL".equalsIgnoreCase(category) || f.getCategory().equalsIgnoreCase(category))
                .filter(f -> status == null || status.isBlank() || "ALL".equalsIgnoreCase(status) || f.getStatus().equalsIgnoreCase(status))
                .filter(f -> matchesSearch(f, search))
                .sorted(comparator)
                .map(f -> toView(f, userRepository.findById(f.getUserId()).orElse(null)))
                .toList();
    }

    @PutMapping("/admin/feedback/{id}")
    public FeedbackView respondAsAdmin(
            @PathVariable Long id,
            @RequestBody AdminFeedbackUpdateRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        User admin = userRepository.findByEmailIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        StudentFeedback fb = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found"));

        if (request.status() != null && !request.status().isBlank()) {
            String st = request.status().trim().toUpperCase(Locale.ROOT);
            if (!List.of("NEW", "IN_PROGRESS", "RESOLVED").contains(st)) {
                throw new IllegalArgumentException("Invalid feedback status.");
            }
            fb.setStatus(st);
        }
        boolean responseAdded = request.adminResponse() != null && !request.adminResponse().isBlank();
        if (responseAdded) {
            fb.setAdminResponse(urlValidationService.sanitizePlainText(request.adminResponse()));
            fb.setRespondedByUserId(admin.getId());
            fb.setRespondedAt(Instant.now());
            if ("NEW".equals(fb.getStatus())) {
                fb.setStatus("RESOLVED");
            }
        }
        fb = feedbackRepository.save(fb);

        User student = userRepository.findById(fb.getUserId()).orElse(null);
        if (student != null && responseAdded) {
            emailService.sendFeedbackResponseEmail(student, fb.getSubject(), fb.getAdminResponse(), fb.getStatus(), fb.getId());
        }
        return toView(fb, student);
    }

    private boolean matchesSearch(StudentFeedback f, String search) {
        if (search == null || search.isBlank()) return true;
        String q = search.toLowerCase(Locale.ROOT).trim();
        User u = userRepository.findById(f.getUserId()).orElse(null);
        return f.getSubject().toLowerCase(Locale.ROOT).contains(q)
                || f.getMessage().toLowerCase(Locale.ROOT).contains(q)
                || (u != null && (u.getFullName().toLowerCase(Locale.ROOT).contains(q) || u.getEmail().toLowerCase(Locale.ROOT).contains(q)));
    }

    private FeedbackView toView(StudentFeedback f, User student) {
        return new FeedbackView(
                f.getId(),
                f.getUserId(),
                student != null ? student.getFullName() : "Student",
                student != null ? student.getEmail() : "",
                f.getCategory(),
                f.getSubject(),
                f.getMessage(),
                f.getRating(),
                f.getStatus(),
                f.getAdminResponse(),
                f.getRespondedAt(),
                f.getCreatedAt(),
                f.getUpdatedAt()
        );
    }

    public record FeedbackSubmitRequest(
            @NotBlank String category,
            @NotBlank String subject,
            @NotBlank String message,
            @Min(1) @Max(5) Integer rating
    ) {}

    public record AdminFeedbackUpdateRequest(String status, String adminResponse) {}

    public record FeedbackView(
            Long id,
            Long userId,
            String studentName,
            String studentEmail,
            String category,
            String subject,
            String message,
            Integer rating,
            String status,
            String adminResponse,
            Instant respondedAt,
            Instant createdAt,
            Instant updatedAt
    ) {}
}
