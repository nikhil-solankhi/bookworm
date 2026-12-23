package com.bookworm.coupon.dto;

import com.bookworm.coupon.entity.DiscountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public final class CouponDtos {

    private CouponDtos() {
    }

    public record CouponValidateRequest(
            @NotBlank String code,
            @NotNull @DecimalMin("0.00") BigDecimal orderSubtotal
    ) {
    }

    public record CouponValidationResponse(
            boolean valid,
            String code,
            BigDecimal discountAmount,
            String message
    ) {
    }

    public record CouponResponse(
            UUID id,
            String code,
            String description,
            DiscountType discountType,
            BigDecimal discountValue,
            BigDecimal minOrderAmount,
            BigDecimal maxDiscountAmount,
            OffsetDateTime validFrom,
            OffsetDateTime validUntil,
            boolean active
    ) {
    }

    public record CreateCouponRequest(
            @NotBlank String code,
            String description,
            @NotNull DiscountType discountType,
            @NotNull @DecimalMin("0.01") BigDecimal discountValue,
            @DecimalMin("0.00") BigDecimal minOrderAmount,
            BigDecimal maxDiscountAmount,
            @NotNull OffsetDateTime validFrom,
            @NotNull OffsetDateTime validUntil,
            Integer maxUsage
    ) {
    }
}
