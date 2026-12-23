package com.bookworm.shipping.controller;

import com.bookworm.security.UserPrincipal;
import com.bookworm.shipping.dto.ShippingDtos.ShipmentResponse;
import com.bookworm.shipping.dto.ShippingDtos.ShippingQuoteRequest;
import com.bookworm.shipping.dto.ShippingDtos.ShippingQuoteResponse;
import com.bookworm.shipping.dto.ShippingDtos.UpdateShipmentStatusRequest;
import com.bookworm.shipping.service.ShippingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shipping")
@RequiredArgsConstructor
@Tag(name = "Shipping", description = "Shipping quotes, shipment tracking, and status updates")
public class ShippingController {

    private final ShippingService shippingService;

    @PostMapping("/quote")
    @Operation(summary = "Calculate shipping fee and estimated delivery date")
    public ShippingQuoteResponse calculateQuote(@Valid @RequestBody ShippingQuoteRequest request) {
        return shippingService.calculateQuote(request.pinCode(), request.subtotal());
    }

    @GetMapping("/orders/{orderId}")
    @Operation(summary = "Track shipment for an order")
    public ShipmentResponse trackByOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID orderId) {
        return shippingService.trackByOrder(orderId, principal.getId(), principal.getRole());
    }

    @PatchMapping("/{shipmentId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update shipment status (Admin only)")
    public ShipmentResponse updateStatus(
            @PathVariable UUID shipmentId,
            @Valid @RequestBody UpdateShipmentStatusRequest request) {
        return shippingService.updateStatus(shipmentId, request);
    }
}
