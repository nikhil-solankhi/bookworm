package com.bookworm.payment.dto;

import com.bookworm.payment.entity.PaymentMethod;
import com.bookworm.payment.entity.PaymentStatus;
import com.bookworm.payment.entity.RefundStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public final class PaymentDtos {

    private PaymentDtos() {
    }

    public record PaymentRequest(
            @NotNull UUID orderId,
            @NotNull PaymentMethod paymentMethod,
            String cardNumber,
            String cardHolderName,
            String expiry,
            String cvv,
            String upiId
    ) {
    }

    public record PaymentResponse(
            UUID id,
            UUID orderId,
            String transactionReference,
            PaymentMethod paymentMethod,
            BigDecimal amount,
            String currency,
            PaymentStatus status,
            String maskedAccount,
            OffsetDateTime paidAt
    ) {
    }

    public record RefundRequest(
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            String reason
    ) {
    }

    public record RefundResponse(
            UUID id,
            UUID paymentId,
            UUID orderId,
            String refundReference,
            BigDecimal amount,
            RefundStatus status,
            String reason,
            OffsetDateTime processedAt
    ) {
    }
}
