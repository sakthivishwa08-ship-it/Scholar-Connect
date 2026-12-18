package com.scholarconnect.notification;

import com.scholarconnect.common.ResourceNotFoundException;
import com.scholarconnect.common.SupportedLanguage;
import com.scholarconnect.user.User;
import com.scholarconnect.user.UserRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class NotificationController {

    private final UserRepository userRepository;
    private final StudentNotificationPreferenceRepository preferenceRepository;
    private final InAppNotificationRepository inAppNotificationRepository;
    private final EmailService emailService;

    public NotificationController(
            UserRepository userRepository,
            StudentNotificationPreferenceRepository preferenceRepository,
            InAppNotificationRepository inAppNotificationRepository,
            EmailService emailService) {
        this.userRepository = userRepository;
        this.preferenceRepository = preferenceRepository;
        this.inAppNotificationRepository = inAppNotificationRepository;
        this.emailService = emailService;
    }

    @GetMapping("/notification-preferences")
    public StudentNotificationPreference getPreferences(@AuthenticationPrincipal UserDetails principal) {
        User user = findUser(principal);
        return emailService.getOrCreatePreferences(user);
    }

    @PutMapping("/notification-preferences")
    public StudentNotificationPreference updatePreferences(
            @AuthenticationPrincipal UserDetails principal,
            @RequestBody NotificationPreferenceRequest request) {
        User user = findUser(principal);
        StudentNotificationPreference pref = emailService.getOrCreatePreferences(user);
        pref.setEmailEnabled(request.emailEnabled());
        pref.setNewScholarshipAlerts(request.newScholarshipAlerts());
        pref.setDeadlineReminders(request.deadlineReminders());
        pref.setApplicationUpdates(request.applicationUpdates());
        if (request.preferredLanguage() != null) {
            pref.setPreferredLanguage(SupportedLanguage.normalize(request.preferredLanguage()));
        }
        return preferenceRepository.save(pref);
    }

    @GetMapping("/notifications")
    public List<InAppNotification> listNotifications(@AuthenticationPrincipal UserDetails principal) {
        User user = findUser(principal);
        return inAppNotificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }

    @PostMapping("/notifications/{id}/read")
    public InAppNotification markRead(@AuthenticationPrincipal UserDetails principal, @PathVariable Long id) {
        User user = findUser(principal);
        InAppNotification notif = inAppNotificationRepository.findById(id)
                .filter(n -> n.getUserId().equals(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        notif.setRead(true);
        return inAppNotificationRepository.save(notif);
    }

    @PutMapping("/notifications/{id}/read")
    public InAppNotification markReadPut(@AuthenticationPrincipal UserDetails principal, @PathVariable Long id) {
        return markRead(principal, id);
    }

    @PostMapping("/notifications/read-all")
    public List<InAppNotification> markAllRead(@AuthenticationPrincipal UserDetails principal) {
        User user = findUser(principal);
        List<InAppNotification> all = inAppNotificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        for (InAppNotification n : all) {
            n.setRead(true);
        }
        return inAppNotificationRepository.saveAll(all);
    }

    private User findUser(UserDetails principal) {
        return userRepository.findByEmailIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public record NotificationPreferenceRequest(
            boolean emailEnabled,
            boolean newScholarshipAlerts,
            boolean deadlineReminders,
            boolean applicationUpdates,
            String preferredLanguage
    ) {}
}
