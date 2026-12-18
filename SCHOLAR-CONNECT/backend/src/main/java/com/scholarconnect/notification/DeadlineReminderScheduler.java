package com.scholarconnect.notification;

import com.scholarconnect.scholarship.LiveStatus;
import com.scholarconnect.scholarship.Scholarship;
import com.scholarconnect.scholarship.ScholarshipFavourite;
import com.scholarconnect.scholarship.ScholarshipFavouriteRepository;
import com.scholarconnect.scholarship.ScholarshipRepository;
import com.scholarconnect.user.User;
import com.scholarconnect.user.UserRepository;
import com.scholarconnect.user.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class DeadlineReminderScheduler {

    private static final Logger log = LoggerFactory.getLogger(DeadlineReminderScheduler.class);
    private static final List<Long> REMINDER_WINDOWS = List.of(7L, 3L, 1L);

    private final ScholarshipRepository scholarshipRepository;
    private final ScholarshipFavouriteRepository favouriteRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public DeadlineReminderScheduler(
            ScholarshipRepository scholarshipRepository,
            ScholarshipFavouriteRepository favouriteRepository,
            UserRepository userRepository,
            EmailService emailService) {
        this.scholarshipRepository = scholarshipRepository;
        this.favouriteRepository = favouriteRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    @Scheduled(cron = "${app.notifications.deadline-cron:0 0 8 * * *}")
    public void sendScheduledDeadlineReminders() {
        LocalDate today = LocalDate.now();
        List<LocalDate> targetDeadlines = REMINDER_WINDOWS.stream().map(today::plusDays).toList();
        List<Scholarship> candidates = scholarshipRepository.findByApplicationDeadlineInAndActiveTrueAndPublishedTrue(targetDeadlines);
        if (candidates.isEmpty()) {
            return;
        }

        List<User> activeStudents = userRepository.findByRoleAndActiveTrue(UserRole.STUDENT);
        for (Scholarship scholarship : candidates) {
            if (scholarship.getLiveStatus() != LiveStatus.CURRENTLY_OPEN && scholarship.getLiveStatus() != LiveStatus.CLOSING_SOON) {
                continue;
            }
            long daysLeft = java.time.temporal.ChronoUnit.DAYS.between(today, scholarship.getApplicationDeadline());
            for (User student : activeStudents) {
                Set<Long> favIds = favouriteRepository.findByUserId(student.getId()).stream()
                        .map(ScholarshipFavourite::getScholarshipId)
                        .collect(Collectors.toSet());
                if (favIds.contains(scholarship.getId()) || student.isEmailVerified()) {
                    emailService.sendDeadlineReminder(student, scholarship, daysLeft);
                }
            }
        }
        log.info("Processed deadline reminders for {} open scholarships.", candidates.size());
    }
}
