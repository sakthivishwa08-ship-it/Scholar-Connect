package com.scholarconnect.auth;

import com.scholarconnect.common.ResourceNotFoundException;
import com.scholarconnect.common.SupportedLanguage;
import com.scholarconnect.notification.EmailService;
import com.scholarconnect.notification.StudentNotificationPreference;
import com.scholarconnect.notification.StudentNotificationPreferenceRepository;
import com.scholarconnect.security.JwtService;
import com.scholarconnect.user.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final StudentProfileRepository profileRepository;
    private final StudentNotificationPreferenceRepository preferenceRepository;
    private final EmailVerificationTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmailService emailService;

    @Value("${app.admin.registration-code}")
    private String adminRegistrationCode;

    public AuthService(
            UserRepository userRepository,
            StudentProfileRepository profileRepository,
            StudentNotificationPreferenceRepository preferenceRepository,
            EmailVerificationTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            EmailService emailService) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.preferenceRepository = preferenceRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.emailService = emailService;
    }

    @Transactional
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email().trim())) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        String lang = SupportedLanguage.normalize(request.preferredLanguage());

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setMobileNumber(request.mobileNumber() != null ? request.mobileNumber().trim() : null);
        user.setRole(UserRole.STUDENT);
        user.setPreferredLanguage(lang);
        user.setEmailVerified(false);
        user = userRepository.save(user);

        StudentProfile profile = new StudentProfile();
        profile.setUser(user);
        profile.setStudentName(user.getFullName());
        profile.setMobileNumber(user.getMobileNumber());
        profile.setPreferredLanguage(lang);
        profileRepository.save(profile);

        StudentNotificationPreference pref = new StudentNotificationPreference();
        pref.setUserId(user.getId());
        pref.setPreferredLanguage(lang);
        preferenceRepository.save(pref);

        String verificationToken = createVerificationToken(user.getId());
        emailService.sendRegistrationAndVerificationEmail(user, verificationToken);

        String jwt = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        return toAuthResponse(user, jwt);
    }

    @Transactional
    public AuthDtos.AuthResponse registerAdmin(AuthDtos.AdminRegisterRequest request) {
        byte[] expected = adminRegistrationCode == null ? new byte[0] : adminRegistrationCode.getBytes(StandardCharsets.UTF_8);
        byte[] provided = request.invitationCode() == null ? new byte[0] : request.invitationCode().trim().getBytes(StandardCharsets.UTF_8);
        if (expected.length == 0 || !MessageDigest.isEqual(expected, provided)) {
            throw new AccessDeniedException("Invalid admin registration invitation code.");
        }
        if (!request.password().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("Password and confirm password do not match.");
        }
        if (userRepository.existsByEmailIgnoreCase(request.email().trim())) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        if (userRepository.existsByUsernameIgnoreCase(request.username().trim())) {
            throw new IllegalArgumentException("This admin username is already taken.");
        }

        String lang = SupportedLanguage.normalize(request.preferredLanguage());
        User admin = new User();
        admin.setFullName(request.fullName().trim());
        admin.setUsername(request.username().trim());
        admin.setEmail(request.email().trim().toLowerCase());
        admin.setPasswordHash(passwordEncoder.encode(request.password()));
        admin.setMobileNumber(request.mobileNumber().trim());
        admin.setRole(UserRole.ADMIN);
        admin.setPreferredLanguage(lang);
        admin.setEmailVerified(false);
        admin = userRepository.save(admin);

        StudentNotificationPreference pref = new StudentNotificationPreference();
        pref.setUserId(admin.getId());
        pref.setPreferredLanguage(lang);
        preferenceRepository.save(pref);

        String verificationToken = createVerificationToken(admin.getId());
        emailService.sendRegistrationAndVerificationEmail(admin, verificationToken);

        String jwt = jwtService.generateToken(admin.getId(), admin.getEmail(), admin.getRole().name());
        return toAuthResponse(admin, jwt);
    }

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim(), request.password()));
        User user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (request.expectedRole() != null && !request.expectedRole().isBlank()) {
            String expected = request.expectedRole().trim().toUpperCase();
            if (!user.getRole().name().equals(expected)) {
                throw new AccessDeniedException("This login portal requires a " + expected + " account.");
            }
        }
        String jwt = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        return toAuthResponse(user, jwt);
    }

    @Transactional
    public void verifyEmail(String token) {
        EmailVerificationToken verification = tokenRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid verification token."));
        if (verification.getUsedAt() != null || verification.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Verification token has expired or already been used.");
        }
        User user = userRepository.findById(verification.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setEmailVerified(true);
        userRepository.save(user);
        verification.setUsedAt(Instant.now());
        tokenRepository.save(verification);
    }

    @Transactional
    public void requestPasswordReset(String email) {
        userRepository.findByEmailIgnoreCase(email.trim()).ifPresent(user -> {
            String token = createVerificationToken(user.getId());
            emailService.sendSensitiveAccountUpdate(
                    user,
                    "Scholar Connect - Password Reset Request",
                    "Use this reset token in the password reset form: " + token,
                    "PWD_RESET:" + token
            );
        });
    }

    @Transactional
    public void resetPassword(AuthDtos.ResetPasswordRequest request) {
        EmailVerificationToken token = tokenRepository.findByToken(request.token())
                .orElseThrow(() -> new IllegalArgumentException("Invalid password reset token."));
        if (token.getUsedAt() != null || token.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Reset token has expired or already been used.");
        }
        User user = userRepository.findById(token.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        token.setUsedAt(Instant.now());
        tokenRepository.save(token);
        emailService.sendSensitiveAccountUpdate(
                user,
                "Scholar Connect - Password Changed",
                "Your Scholar Connect account password was updated.",
                "PWD_CHANGED:" + Instant.now().getEpochSecond()
        );
    }

    public AuthDtos.AuthResponse currentUser(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return toAuthResponse(user, null);
    }

    @Transactional
    public void changePassword(String email, AuthDtos.ChangePasswordRequest request) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        emailService.sendSensitiveAccountUpdate(
                user,
                "Scholar Connect - Password Changed",
                "Your Scholar Connect account password was changed.",
                "PWD_CHANGED:" + Instant.now().getEpochSecond()
        );
    }

    public void resendVerification(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.isEmailVerified()) {
            return;
        }
        String token = createVerificationToken(user.getId());
        emailService.sendRegistrationAndVerificationEmail(user, token);
    }

    private String createVerificationToken(Long userId) {
        EmailVerificationToken token = new EmailVerificationToken();
        token.setUserId(userId);
        token.setToken(UUID.randomUUID().toString());
        token.setExpiresAt(Instant.now().plus(24, ChronoUnit.HOURS));
        tokenRepository.save(token);
        return token.getToken();
    }

    private AuthDtos.AuthResponse toAuthResponse(User user, String token) {
        return new AuthDtos.AuthResponse(
                token,
                jwtService.getExpirationSeconds(),
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name(),
                SupportedLanguage.normalize(user.getPreferredLanguage()),
                user.isEmailVerified()
        );
    }
}
