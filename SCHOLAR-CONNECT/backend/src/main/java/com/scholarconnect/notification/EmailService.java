package com.scholarconnect.notification;

import com.scholarconnect.common.SupportedLanguage;
import com.scholarconnect.scholarship.Scholarship;
import com.scholarconnect.scholarship.ScholarshipTranslation;
import com.scholarconnect.scholarship.ScholarshipTranslationRepository;
import com.scholarconnect.user.User;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final EmailNotificationRepository emailNotificationRepository;
    private final StudentNotificationPreferenceRepository preferenceRepository;
    private final ScholarshipTranslationRepository translationRepository;
    private final InAppNotificationRepository inAppNotificationRepository;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${app.mail.from:no-reply@scholarconnect.local}")
    private String mailFrom;

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    public EmailService(
            @Autowired(required = false) JavaMailSender mailSender,
            TemplateEngine templateEngine,
            EmailNotificationRepository emailNotificationRepository,
            StudentNotificationPreferenceRepository preferenceRepository,
            ScholarshipTranslationRepository translationRepository,
            InAppNotificationRepository inAppNotificationRepository) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.emailNotificationRepository = emailNotificationRepository;
        this.preferenceRepository = preferenceRepository;
        this.translationRepository = translationRepository;
        this.inAppNotificationRepository = inAppNotificationRepository;
    }

    public StudentNotificationPreference getOrCreatePreferences(User user) {
        return preferenceRepository.findByUserId(user.getId()).orElseGet(() -> {
            StudentNotificationPreference pref = new StudentNotificationPreference();
            pref.setUserId(user.getId());
            pref.setPreferredLanguage(SupportedLanguage.normalize(user.getPreferredLanguage()));
            return preferenceRepository.save(pref);
        });
    }

    public void sendRegistrationAndVerificationEmail(User user, String verificationToken) {
        String lang = SupportedLanguage.normalize(user.getPreferredLanguage());
        String dedupKey = "REG_VERIFY:" + user.getId() + ":" + verificationToken;
        if (emailNotificationRepository.existsByDedupKey(dedupKey)) {
            return;
        }

        String verifyUrl = frontendUrl + "/verify-email?token=" + verificationToken;
        Context ctx = new Context();
        String subject = switch (lang) {
            case "ta" -> "Scholar Connect - மின்னஞ்சல் சரிபார்ப்பு மற்றும் வரவேற்பு";
            case "hi" -> "Scholar Connect - ईमेल सत्यापन और स्वागत";
            case "te" -> "Scholar Connect - ఇమెయిల్ ధృవీకరణ మరియు స్వాగతం";
            case "ml" -> "Scholar Connect - ഇമെയിൽ സ്ഥിരീകരണവും സ്വാഗതവും";
            case "kn" -> "Scholar Connect - ಇಮೇಲ್ ಪರಿಶೀಲನೆ ಮತ್ತು ಸ್ವಾಗತ";
            default -> "Welcome to Scholar Connect - Verify your email";
        };
        ctx.setVariable("subject", subject);
        ctx.setVariable("greeting", greetingFor(lang, user.getFullName()));
        ctx.setVariable("introText", welcomeBodyFor(lang));
        ctx.setVariable("actionUrl", verifyUrl);
        ctx.setVariable("actionLabel", verifyActionLabelFor(lang));
        ctx.setVariable("footerNote", footerFor(lang));

        String html = templateEngine.process("email/welcome-verification", ctx);
        dispatchAndRecord(user.getId(), null, "REGISTRATION_VERIFICATION", lang, user.getEmail(), subject, html, dedupKey);
    }

    public void sendSensitiveAccountUpdate(User user, String updateTitle, String updateBody, String dedupSuffix) {
        if (!user.isEmailVerified()) {
            log.info("Skipping sensitive account email for unverified userId={}", user.getId());
            return;
        }
        StudentNotificationPreference pref = getOrCreatePreferences(user);
        if (!pref.isEmailEnabled()) {
            return;
        }
        String lang = SupportedLanguage.normalize(pref.getPreferredLanguage());
        String dedupKey = "ACCOUNT_UPDATE:" + user.getId() + ":" + dedupSuffix;
        if (emailNotificationRepository.existsByDedupKey(dedupKey)) {
            return;
        }
        Context ctx = new Context();
        ctx.setVariable("subject", updateTitle);
        ctx.setVariable("greeting", greetingFor(lang, user.getFullName()));
        ctx.setVariable("introText", updateBody);
        ctx.setVariable("actionUrl", frontendUrl + "/student/settings");
        ctx.setVariable("actionLabel", "Review Account Settings");
        ctx.setVariable("footerNote", footerFor(lang));

        String html = templateEngine.process("email/welcome-verification", ctx);
        dispatchAndRecord(user.getId(), null, "ACCOUNT_UPDATE", lang, user.getEmail(), updateTitle, html, dedupKey);
    }

    @Async
    public void sendBulkNewScholarshipAlerts(Scholarship scholarship, List<User> targetUsers) {
        for (User user : targetUsers) {
            StudentNotificationPreference pref = getOrCreatePreferences(user);
            if (!pref.isEmailEnabled() || !pref.isNewScholarshipAlerts()) {
                continue;
            }
            sendScholarshipEmail(user, scholarship, "NEW_SCHOLARSHIP",
                    "NEW_SCHOL:" + user.getId() + ":" + scholarship.getId(),
                    pref.getPreferredLanguage(), null);
        }
    }

    public void sendDeadlineReminder(User user, Scholarship scholarship, long daysRemaining) {
        StudentNotificationPreference pref = getOrCreatePreferences(user);
        if (!pref.isEmailEnabled() || !pref.isDeadlineReminders()) {
            return;
        }
        String dedupKey = "DEADLINE_" + daysRemaining + "D:" + user.getId() + ":" + scholarship.getId() + ":" + scholarship.getApplicationDeadline();
        sendScholarshipEmail(user, scholarship, "DEADLINE_REMINDER_" + daysRemaining + "D", dedupKey, pref.getPreferredLanguage(), daysRemaining);
    }

    public void sendApplicationStatusUpdate(User user, Scholarship scholarship, String newStatus, String appCode) {
        sendApplicationStatusUpdate(user, scholarship, newStatus, appCode, null);
    }

    public void sendApplicationStatusUpdate(User user, Scholarship scholarship, String newStatus, String appCode, String remarks) {
        String normalized = newStatus == null ? "UPDATED" : newStatus.trim().toUpperCase();
        String subject;
        String messageBody;
        switch (normalized) {
            case "SUBMITTED" -> {
                subject = "Scholar Connect – Application Submitted Successfully";
                messageBody = "Your application for " + scholarship.getTitle() + " has been successfully submitted. Application Reference: " + appCode + ". You can track your application status through your Scholar Connect dashboard.";
            }
            case "UNDER_REVIEW" -> {
                subject = "Scholar Connect – Your Scholarship Application Is Under Review";
                messageBody = "Your application (" + appCode + ") for " + scholarship.getTitle() + " is currently being reviewed and processed by the administration.";
            }
            case "DOCUMENT_VERIFICATION" -> {
                subject = "Scholar Connect – Document Verification Started";
                messageBody = "Document verification has started for your " + scholarship.getTitle() + " application (" + appCode + ").";
            }
            case "ADDITIONAL_DOCUMENTS_REQUIRED" -> {
                subject = "Scholar Connect – Additional Documents Required";
                messageBody = "Additional documents are required for your " + scholarship.getTitle() + " application (" + appCode + ")."
                        + (remarks != null && !remarks.isBlank() ? " Admin Remarks: " + remarks : "")
                        + " Please log in to Scholar Connect and upload the requested documents.";
            }
            case "APPROVED" -> {
                subject = "Scholar Connect – Scholarship Application Approved";
                messageBody = "Congratulations! Your application (" + appCode + ") for " + scholarship.getTitle() + " has been approved."
                        + (remarks != null && !remarks.isBlank() ? " Remarks: " + remarks : "");
            }
            case "REJECTED" -> {
                subject = "Scholar Connect – Application Status Update";
                messageBody = "Your application (" + appCode + ") for " + scholarship.getTitle() + " has been rejected."
                        + (remarks != null && !remarks.isBlank() ? " Reason: " + remarks : "");
            }
            default -> {
                subject = "Scholar Connect – Application Status Updated";
                messageBody = "Your application (" + appCode + ") for " + scholarship.getTitle() + " is now " + normalized + ".";
            }
        }

        createInAppNotification(user.getId(), scholarship.getId(), subject, messageBody, "APPLICATION_" + normalized);

        StudentNotificationPreference pref = getOrCreatePreferences(user);
        if (!pref.isEmailEnabled() || !pref.isApplicationUpdates()) {
            return;
        }
        String dedupKey = "APP_STATUS:" + user.getId() + ":" + appCode + ":" + normalized;
        if (emailNotificationRepository.existsByDedupKey(dedupKey)) {
            return;
        }

        String lang = SupportedLanguage.normalize(pref.getPreferredLanguage());
        Context ctx = new Context();
        ctx.setVariable("subject", subject);
        ctx.setVariable("bannerSubtitle", "Application Status Update · " + appCode);
        ctx.setVariable("greeting", greetingFor(lang, user.getFullName()));
        ctx.setVariable("scholarshipTitle", scholarship.getTitle());
        ctx.setVariable("scholarshipDescription", messageBody);
        ctx.setVariable("deadlineLabel", "Application Reference / Status:");
        ctx.setVariable("deadlineValue", appCode + " · " + normalized);
        ctx.setVariable("eligibilityLabel", "Administration Remarks:");
        ctx.setVariable("eligibilitySummary", remarks != null && !remarks.isBlank() ? remarks : "Check your Application Tracking page for timeline details.");
        ctx.setVariable("officialWebsiteUrl", scholarship.getOfficialWebsiteUrl() != null ? scholarship.getOfficialWebsiteUrl() : frontendUrl + "/student/tracking");
        ctx.setVariable("officialWebsiteLabel", scholarship.getOfficialWebsiteUrl() != null ? labelsFor(lang).get("officialWebsite") : "Track Application");
        ctx.setVariable("applicationPortalUrl", frontendUrl + "/student/tracking?code=" + appCode);
        ctx.setVariable("applyPortalLabel", "Open Application Tracking");
        ctx.setVariable("footerNote", footerFor(lang));

        String html = templateEngine.process("email/scholarship-notification", ctx);
        dispatchAndRecord(user.getId(), scholarship.getId(), "APPLICATION_" + normalized, lang, user.getEmail(), subject, html, dedupKey);
    }

    public void sendSavedScholarshipChangeAlert(User user, Scholarship scholarship, String changeSummary) {
        createInAppNotification(user.getId(), scholarship.getId(),
                "Update on saved scholarship",
                scholarship.getTitle() + ": " + changeSummary,
                "SCHOLARSHIP_CHANGE");
        StudentNotificationPreference pref = getOrCreatePreferences(user);
        if (!pref.isEmailEnabled()) {
            return;
        }
        String dedupKey = "SCHOL_CHANGE:" + user.getId() + ":" + scholarship.getId() + ":" + Instant.now().getEpochSecond() / 3600;
        sendScholarshipEmail(user, scholarship, "SCHOLARSHIP_CHANGE", dedupKey, pref.getPreferredLanguage(), null);
    }

    private void sendScholarshipEmail(User user, Scholarship scholarship, String type, String dedupKey, String preferredLang, Long daysRemaining) {
        if (emailNotificationRepository.existsByDedupKey(dedupKey)) {
            return;
        }
        String lang = SupportedLanguage.normalize(preferredLang);
        Optional<ScholarshipTranslation> translationOpt = translationRepository.findByScholarshipIdAndLanguageCode(scholarship.getId(), lang);

        String title = translationOpt.map(ScholarshipTranslation::getTitle).orElse(scholarship.getTitle());
        String description = translationOpt.map(ScholarshipTranslation::getDescription).orElse(scholarship.getDescription());
        String eligibility = translationOpt.map(ScholarshipTranslation::getEligibility)
                .filter(s -> s != null && !s.isBlank())
                .orElse(scholarship.getEligibilitySummary() != null ? scholarship.getEligibilitySummary() : "Check official website for full eligibility criteria.");

        String deadlineText = scholarship.getApplicationDeadline() != null
                ? scholarship.getApplicationDeadline().toString()
                : "Verification required (check official website)";

        String subject = daysRemaining != null
                ? String.format("Reminder (%dd left): %s", daysRemaining, title)
                : String.format("Scholar Connect: %s", title);

        Map<String, String> labels = labelsFor(lang);
        Context ctx = new Context();
        ctx.setVariable("subject", subject);
        ctx.setVariable("bannerSubtitle", labels.get("banner"));
        ctx.setVariable("greeting", greetingFor(lang, user.getFullName()));
        ctx.setVariable("scholarshipTitle", title);
        ctx.setVariable("scholarshipDescription", description);
        ctx.setVariable("deadlineLabel", labels.get("deadline"));
        ctx.setVariable("deadlineValue", deadlineText);
        ctx.setVariable("eligibilityLabel", labels.get("eligibility"));
        ctx.setVariable("eligibilitySummary", eligibility);
        ctx.setVariable("officialWebsiteUrl", scholarship.getOfficialWebsiteUrl());
        ctx.setVariable("officialWebsiteLabel", labels.get("officialWebsite"));
        ctx.setVariable("applicationPortalUrl", scholarship.getApplicationPortalUrl() != null ? scholarship.getApplicationPortalUrl() : scholarship.getOfficialWebsiteUrl());
        ctx.setVariable("applyPortalLabel", labels.get("applyPortal"));
        ctx.setVariable("footerNote", footerFor(lang));

        String html = templateEngine.process("email/scholarship-notification", ctx);
        dispatchAndRecord(user.getId(), scholarship.getId(), type, lang, user.getEmail(), subject, html, dedupKey);
        createInAppNotification(user.getId(), scholarship.getId(), subject, description, type);
    }

    public boolean isMailEnabled() {
        return mailEnabled && mailSender != null;
    }

    public void sendFeedbackResponseEmail(User student, String feedbackSubject, String adminResponse, String status, Long feedbackId) {
        String subject = "Scholar Connect – Response to Your Feedback";
        String body = "An administrator responded to your feedback \"" + feedbackSubject + "\" (Status: " + status + "): " + adminResponse;
        createInAppNotification(student.getId(), null, subject, body, "FEEDBACK_RESPONSE");

        StudentNotificationPreference pref = getOrCreatePreferences(student);
        if (!pref.isEmailEnabled()) {
            return;
        }
        String dedupKey = "FEEDBACK_RESP:" + student.getId() + ":" + feedbackId + ":" + status + ":" + Math.abs(adminResponse.hashCode());
        if (emailNotificationRepository.existsByDedupKey(dedupKey)) {
            return;
        }
        String lang = SupportedLanguage.normalize(pref.getPreferredLanguage());
        Context ctx = new Context();
        ctx.setVariable("subject", subject);
        ctx.setVariable("greeting", greetingFor(lang, student.getFullName()));
        ctx.setVariable("introText", body);
        ctx.setVariable("actionUrl", frontendUrl + "/student/feedback");
        ctx.setVariable("actionLabel", "View Feedback & Response");
        ctx.setVariable("footerNote", footerFor(lang));

        String html = templateEngine.process("email/welcome-verification", ctx);
        dispatchAndRecord(student.getId(), null, "FEEDBACK_RESPONSE", lang, student.getEmail(), subject, html, dedupKey);
    }

    private void dispatchAndRecord(Long userId, Long scholarshipId, String type, String lang, String recipient, String subject, String html, String dedupKey) {
        EmailNotification record = new EmailNotification();
        record.setUserId(userId);
        record.setScholarshipId(scholarshipId);
        record.setNotificationType(type);
        record.setLanguageCode(lang);
        record.setRecipientEmail(recipient);
        record.setSubject(subject);
        record.setDedupKey(dedupKey);

        if (!mailEnabled || mailSender == null) {
            record.setStatus("SKIPPED");
            record.setErrorMessage("SMTP delivery is disabled (app.mail.enabled=false). Configure MAIL_HOST, MAIL_USERNAME, MAIL_PASSWORD, and MAIL_ENABLED=true.");
            emailNotificationRepository.save(record);
            return;
        }

        int maxAttempts = 2;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
                helper.setFrom(mailFrom);
                helper.setTo(recipient);
                helper.setSubject(subject);
                helper.setText(html, true);
                mailSender.send(message);
                record.setStatus("SENT");
                record.setSentAt(Instant.now());
                record.setErrorMessage(null);
                emailNotificationRepository.save(record);
                return;
            } catch (Exception ex) {
                log.warn("Email attempt {}/{} failed for type={} to={}: {}", attempt, maxAttempts, type, recipient, ex.getMessage());
                record.setStatus("FAILED");
                record.setErrorMessage(ex.getMessage());
                if (attempt < maxAttempts) {
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }
        emailNotificationRepository.save(record);
    }

    public void createInAppNotification(Long userId, Long scholarshipId, String title, String message, String type) {
        InAppNotification notif = new InAppNotification();
        notif.setUserId(userId);
        notif.setScholarshipId(scholarshipId);
        notif.setTitle(title);
        notif.setMessage(message);
        notif.setNotificationType(type);
        inAppNotificationRepository.save(notif);
    }

    private String greetingFor(String lang, String name) {
        String safeName = name == null || name.isBlank() ? "Student" : name;
        return switch (lang) {
            case "ta" -> "வணக்கம் " + safeName + ",";
            case "hi" -> "नमस्ते " + safeName + ",";
            case "te" -> "నమస్కారం " + safeName + ",";
            case "ml" -> "നമസ്കാരം " + safeName + ",";
            case "kn" -> "ನಮಸ್ಕಾರ " + safeName + ",";
            default -> "Hello " + safeName + ",";
        };
    }

    private String welcomeBodyFor(String lang) {
        return switch (lang) {
            case "ta" -> "Scholar Connect கணக்கிற்கு வரவேற்கிறோம். முக்கிய அறிவிப்புகளைப் பெற உங்கள் மின்னஞ்சலைச் சரிபார்க்கவும்.";
            case "hi" -> "Scholar Connect में आपका स्वागत है। महत्वपूर्ण अलर्ट प्राप्त करने के लिए कृपया अपना ईमेल सत्यापित करें।";
            case "te" -> "Scholar Connect కు స్వాగతం. ముఖ్యమైన అలర్ట్‌ల కోసం దయచేసి మీ ఇమెయిల్‌ను ధృవీకరించండి.";
            case "ml" -> "Scholar Connect-ലേക്ക് സ്വാഗതം. പ്രധാന അറിയിപ്പുകൾ ലഭിക്കാൻ ദയവായി നിങ്ങളുടെ ഇമെയിൽ സ്ഥിരീകരിക്കുക.";
            case "kn" -> "Scholar Connect ಗೆ ಸ್ವಾಗತ. ಪ್ರಮುಖ ಸೂಚನೆಗಳನ್ನು ಪಡೆಯಲು ದಯವಿಟ್ಟು ನಿಮ್ಮ ಇಮೇಲ್ ಪರಿಶೀಲಿಸಿ.";
            default -> "Welcome to Scholar Connect. Please verify your email address to enable important account and scholarship alerts.";
        };
    }

    private String verifyActionLabelFor(String lang) {
        return switch (lang) {
            case "ta" -> "மின்னஞ்சலைச் சரிபார்க்கவும்";
            case "hi" -> "ईमेल सत्यापित करें";
            case "te" -> "ఇమెయిల్ ధృవీకరించండి";
            case "ml" -> "ഇമെയിൽ സ്ഥിരീകരിക്കുക";
            case "kn" -> "ಇಮೇಲ್ ಪರಿಶೀಲಿಸಿ";
            default -> "Verify Email Address";
        };
    }

    private String footerFor(String lang) {
        return switch (lang) {
            case "ta" -> "தகுதி மற்றும் இறுதித் தேதியை அதிகாரப்பூர்வ இணையதளத்தில் எப்போதும் சரிபார்க்கவும்.";
            case "hi" -> "पात्रता और अंतिम तिथि की पुष्टि हमेशा आधिकारिक वेबसाइट पर करें।";
            case "te" -> "అర్హత మరియు చివరి తేదీని ఎల్లప్పుడూ అధికారిక వెబ్‌సైట్‌లో ధృవీకరించండి.";
            case "ml" -> "യോഗ്യതയും അവസാന തീയതിയും എല്ലായ്പ്പോഴും ഔദ്യോഗിക വെബ്‌സൈറ്റിൽ പരിശോധിക്കുക.";
            case "kn" -> "ಅರ್ಹತೆ ಮತ್ತು ಕೊನೆಯ ದಿನಾಂಕವನ್ನು ಯಾವಾಗಲೂ ಅಧಿಕೃತ ವೆಬ್‌ಸೈಟ್‌ನಲ್ಲಿ ಪರಿಶೀಲಿಸಿ.";
            default -> "Always verify final eligibility and deadlines directly on the official scholarship provider's website.";
        };
    }

    private Map<String, String> labelsFor(String lang) {
        return switch (lang) {
            case "ta" -> Map.of("banner", "உதவித்தொகை அறிவிப்பு", "deadline", "விண்ணப்ப இறுதித் தேதி:", "eligibility", "தகுதிச் சுருக்கம்:", "officialWebsite", "அதிகாரப்பூர்வ இணையதளம்", "applyPortal", "விண்ணப்ப தளம்");
            case "hi" -> Map.of("banner", "छात्रवृत्ति सूचना", "deadline", "आवेदन की अंतिम तिथि:", "eligibility", "पात्रता सारांश:", "officialWebsite", "आधिकारिक वेबसाइट", "applyPortal", "आवेदन पोर्टल");
            case "te" -> Map.of("banner", "ఉపకారవేతన సమాచారం", "deadline", "దరఖాస్తు చివరి తేదీ:", "eligibility", "అర్హత సారాంశం:", "officialWebsite", "అధికారిక వెబ్‌సైట్", "applyPortal", "దరఖాస్తు పోర్టల్");
            case "ml" -> Map.of("banner", "സ്കോളർഷിപ്പ് അറിയിപ്പ്", "deadline", "അവസാന തീയതി:", "eligibility", "യോഗ്യതാ സംഗ്രഹം:", "officialWebsite", "ഔദ്യോഗിക വെബ്സൈറ്റ്", "applyPortal", "അപേക്ഷാ പോർട്ടൽ");
            case "kn" -> Map.of("banner", "ವಿದ್ಯಾರ್ಥಿವೇತನ ಸೂಚನೆ", "deadline", "ಕೊನೆಯ ದಿನಾಂಕ:", "eligibility", "ಅರ್ಹತೆ ಸಾರಾಂಶ:", "officialWebsite", "ಅಧಿಕೃತ ವೆಬ್‌ಸೈಟ್", "applyPortal", "ಅರ್ಜಿ ಪೋರ್ಟಲ್");
            default -> Map.of("banner", "Scholarship Notification", "deadline", "Application Deadline:", "eligibility", "Eligibility Summary:", "officialWebsite", "Visit Official Website", "applyPortal", "Visit Application Portal");
        };
    }
}
