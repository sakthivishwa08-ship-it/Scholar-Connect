package com.scholarconnect.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() {}

    public record RegisterRequest(
            @NotBlank @Size(max = 150) String fullName,
            @NotBlank @Email @Size(max = 190) String email,
            @NotBlank @Size(min = 6, max = 100) String password,
            @Size(max = 20) String mobileNumber,
            String preferredLanguage
    ) {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6) String password,
            String expectedRole
    ) {}

    public record AdminRegisterRequest(
            @NotBlank @Size(max = 150) String fullName,
            @NotBlank @Email @Size(max = 190) String email,
            @NotBlank @Size(max = 20) String mobileNumber,
            @NotBlank @Size(min = 3, max = 80) String username,
            @NotBlank @Size(min = 6, max = 100) String password,
            @NotBlank @Size(min = 6, max = 100) String confirmPassword,
            @NotBlank String invitationCode,
            String preferredLanguage
    ) {}

    public record AuthResponse(
            String accessToken,
            long expiresIn,
            Long userId,
            String fullName,
            String email,
            String role,
            String preferredLanguage,
            boolean emailVerified
    ) {}

    public record ForgotPasswordRequest(@NotBlank @Email String email) {}

    public record ResetPasswordRequest(
            @NotBlank String token,
            @NotBlank @Size(min = 6, max = 100) String newPassword
    ) {}

    public record ChangePasswordRequest(
            @NotBlank String currentPassword,
            @NotBlank @Size(min = 6, max = 100) String newPassword
    ) {}
}
