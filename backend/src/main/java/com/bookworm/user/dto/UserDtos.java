package com.bookworm.user.dto;

import com.bookworm.user.entity.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class UserDtos {

    private UserDtos() {
    }

    public record UserProfileResponse(
            UUID id,
            String firstName,
            String lastName,
            String email,
            String phone,
            UserRole role,
            Integer giftPoints
    ) {
    }

    public record UpdateProfileRequest(
            @NotBlank String firstName,
            @NotBlank String lastName,
            String phone
    ) {
    }

    public record AddressRequest(
            @NotBlank String firstName,
            @NotBlank String lastName,
            @NotBlank @Email String email,
            @NotBlank String phone,
            @NotBlank String addressLine,
            @NotBlank String city,
            @NotBlank String state,
            @NotBlank @Pattern(regexp = "^[0-9A-Za-z -]{4,12}$", message = "Invalid PIN/postal code") String pinCode,
            @NotBlank String country,
            boolean isDefault
    ) {
    }

    public record AddressResponse(
            UUID id,
            String firstName,
            String lastName,
            String email,
            String phone,
            String addressLine,
            String city,
            String state,
            String pinCode,
            String country,
            boolean isDefault
    ) {
    }

    public record WalletTransactionResponse(
            UUID id,
            UUID orderId,
            String transactionType,
            Integer points,
            String description,
            OffsetDateTime createdAt
    ) {
    }

    public record WalletResponse(
            Integer giftPoints,
            BigDecimal pointsValueInr,
            List<WalletTransactionResponse> transactions
    ) {
    }
}
