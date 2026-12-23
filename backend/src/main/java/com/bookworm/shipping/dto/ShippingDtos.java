package com.bookworm.shipping.dto;

import com.bookworm.shipping.entity.ShipmentStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class ShippingDtos {

    private ShippingDtos() {
    }

    public record ShippingQuoteRequest(
            @NotBlank String pinCode,
            @NotNull @DecimalMin("0.00") BigDecimal subtotal
    ) {
    }

    public record ShippingQuoteResponse(
            BigDecimal shippingFee,
            LocalDate estimatedDeliveryDate,
            String formattedDeliveryDate
    ) {
    }

    public record ShipmentEventResponse(
            ShipmentStatus status,
            String location,
            String description,
            OffsetDateTime occurredAt
    ) {
    }

    public record ShipmentResponse(
            UUID id,
            UUID orderId,
            String trackingNumber,
            String carrier,
            ShipmentStatus status,
            BigDecimal shippingFee,
            LocalDate estimatedDeliveryDate,
            String formattedDeliveryDate,
            List<ShipmentEventResponse> events
    ) {
    }

    public record UpdateShipmentStatusRequest(
            @NotNull ShipmentStatus status,
            String location,
            @NotBlank String description
    ) {
    }
}
