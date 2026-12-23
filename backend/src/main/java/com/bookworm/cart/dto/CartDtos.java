package com.bookworm.cart.dto;

import com.bookworm.catalog.entity.BookFormat;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public final class CartDtos {

    private CartDtos() {
    }

    public record AddToCartRequest(
            @NotNull UUID bookId,
            @NotNull @Min(1) @Max(50) Integer quantity
    ) {
    }

    public record UpdateCartItemRequest(
            @NotNull @Min(0) @Max(50) Integer quantity
    ) {
    }

    public record ApplyCouponRequest(
            @NotBlank @Size(min = 2, max = 50) String couponCode
    ) {
    }

    public record CartItemResponse(
            UUID bookId,
            String title,
            String authorName,
            String shortDescription,
            BookFormat format,
            List<String> categories,
            BigDecimal unitPrice,
            Integer quantity,
            BigDecimal lineTotal,
            String deliveryEstimateLabel,
            String coverImageUrl,
            String coverThemeColor
    ) {
    }

    public record CartResponse(
            UUID id,
            int itemCount,
            List<CartItemResponse> items,
            BigDecimal subtotalAmount,
            BigDecimal taxAmount,
            BigDecimal shippingAmount,
            String appliedCouponCode,
            BigDecimal discountAmount,
            BigDecimal totalAmount
    ) {
    }
}
