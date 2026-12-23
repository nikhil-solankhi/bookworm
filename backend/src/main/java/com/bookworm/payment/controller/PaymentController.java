package com.bookworm.payment.controller;

import com.bookworm.payment.dto.PaymentDtos.PaymentRequest;
import com.bookworm.payment.dto.PaymentDtos.PaymentResponse;
import com.bookworm.payment.dto.PaymentDtos.RefundRequest;
import com.bookworm.payment.dto.PaymentDtos.RefundResponse;
import com.bookworm.payment.service.PaymentService;
import com.bookworm.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Card, UPI, and Wallet payment processing and refunds")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @Operation(summary = "Process payment for a placed order")
    public PaymentResponse processPayment(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody PaymentRequest request) {
        return paymentService.processPayment(principal.getId(), principal.getRole(), request);
    }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "Get payment details by order ID")
    public PaymentResponse getPaymentByOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID orderId) {
        return paymentService.getPaymentByOrder(orderId, principal.getId(), principal.getRole());
    }

    @PostMapping("/{paymentId}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Process a refund for a payment (Admin only)")
    public RefundResponse processRefund(
            @PathVariable UUID paymentId,
            @Valid @RequestBody RefundRequest request) {
        return paymentService.processRefund(paymentId, request);
    }
}
