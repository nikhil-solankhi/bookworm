package com.bookworm.auth.dto;

import com.bookworm.user.dto.UserDtos.UserProfileResponse;
import com.bookworm.user.entity.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank @Size(max = 100) String firstName,
            @NotBlank @Size(max = 100) String lastName,
            @NotBlank @Email String email,
            @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid phone number") String phone,
            @NotBlank @Size(min = 8, max = 100) String password,
            String guestToken
    ) {
    }

    public record LoginRequest(
            @NotBlank String identifier,
            @NotBlank String password,
            String guestToken
    ) {
    }

    public record ForgotPasswordRequest(
            @NotBlank @Email String email
    ) {
    }

    public record RefreshTokenRequest(
            @NotBlank String refreshToken
    ) {
    }

    public record GuestSessionResponse(
            String guestToken,
            UserRole role,
            OffsetDateTime expiresAt
    ) {
    }

    public record AuthResponse(
            String accessToken,
            String refreshToken,
            String tokenType,
            long expiresInSeconds,
            UserProfileResponse user
    ) {
    }
}
