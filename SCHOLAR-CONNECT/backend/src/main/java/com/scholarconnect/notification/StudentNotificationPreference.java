package com.scholarconnect.notification;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "student_notification_preferences")
public class StudentNotificationPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "email_enabled", nullable = false)
    private boolean emailEnabled = true;

    @Column(name = "new_scholarship_alerts", nullable = false)
    private boolean newScholarshipAlerts = true;

    @Column(name = "deadline_reminders", nullable = false)
    private boolean deadlineReminders = true;

    @Column(name = "application_updates", nullable = false)
    private boolean applicationUpdates = true;

    @Column(name = "preferred_language", nullable = false, length = 10)
    private String preferredLanguage = "en";

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @PrePersist
    @PreUpdate
    public void onSave() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public boolean isEmailEnabled() { return emailEnabled; }
    public void setEmailEnabled(boolean emailEnabled) { this.emailEnabled = emailEnabled; }
    public boolean isNewScholarshipAlerts() { return newScholarshipAlerts; }
    public void setNewScholarshipAlerts(boolean newScholarshipAlerts) { this.newScholarshipAlerts = newScholarshipAlerts; }
    public boolean isDeadlineReminders() { return deadlineReminders; }
    public void setDeadlineReminders(boolean deadlineReminders) { this.deadlineReminders = deadlineReminders; }
    public boolean isApplicationUpdates() { return applicationUpdates; }
    public void setApplicationUpdates(boolean applicationUpdates) { this.applicationUpdates = applicationUpdates; }
    public String getPreferredLanguage() { return preferredLanguage; }
    public void setPreferredLanguage(String preferredLanguage) { this.preferredLanguage = preferredLanguage; }
}
