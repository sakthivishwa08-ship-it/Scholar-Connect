package com.scholarconnect.config;

import com.scholarconnect.notification.StudentNotificationPreference;
import com.scholarconnect.notification.StudentNotificationPreferenceRepository;
import com.scholarconnect.user.StudentProfile;
import com.scholarconnect.user.StudentProfileRepository;
import com.scholarconnect.user.User;
import com.scholarconnect.user.UserRepository;
import com.scholarconnect.user.UserRole;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner ensureDefaultDemoUsers(
            UserRepository userRepository,
            StudentProfileRepository profileRepository,
            StudentNotificationPreferenceRepository preferenceRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            if (!userRepository.existsByEmailIgnoreCase("admin@scholarconnect.demo")) {
                User admin = new User();
                admin.setFullName("Administrator");
                admin.setEmail("admin@scholarconnect.demo");
                admin.setPasswordHash(passwordEncoder.encode("Admin@1234"));
                admin.setRole(UserRole.ADMIN);
                admin.setPreferredLanguage("en");
                admin.setEmailVerified(true);
                userRepository.save(admin);
            }
            if (!userRepository.existsByEmailIgnoreCase("student@example.com")) {
                User student = new User();
                student.setFullName("Sample Student");
                student.setEmail("student@example.com");
                student.setPasswordHash(passwordEncoder.encode("Student@1234"));
                student.setRole(UserRole.STUDENT);
                student.setPreferredLanguage("en");
                student.setEmailVerified(true);
                student = userRepository.save(student);

                StudentProfile profile = new StudentProfile();
                profile.setUser(student);
                profile.setStudentName("Sample Student");
                profile.setCourseName("B.Tech CSE");
                profile.setEducationLevel("Undergraduate");
                profile.setState("Tamil Nadu");
                profile.setPreferredLanguage("en");
                profileRepository.save(profile);

                StudentNotificationPreference pref = new StudentNotificationPreference();
                pref.setUserId(student.getId());
                pref.setPreferredLanguage("en");
                preferenceRepository.save(pref);
            }
        };
    }
}
