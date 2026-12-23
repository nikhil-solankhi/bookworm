package com.bookworm.order.controller;

import com.bookworm.cart.dto.CartDtos.CartResponse;
import com.bookworm.common.dto.PagedResponse;
import com.bookworm.order.dto.OrderDtos.CancelOrderRequest;
import com.bookworm.order.dto.OrderDtos.CheckoutRequest;
import com.bookworm.order.dto.OrderDtos.OrderResponse;
import com.bookworm.order.entity.OrderStatus;
import com.bookworm.order.service.OrderService;
import com.bookworm.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Checkout, order history, 48-hour cancellation, returns, and Buy It Again")
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Checkout active cart and create an order")
    public OrderResponse checkout(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CheckoutRequest request) {
        return orderService.checkout(principal.getId(), request);
    }

    @GetMapping
    @Operation(summary = "List current user's orders")
    public PagedResponse<OrderResponse> listOrders(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return orderService.listOrders(principal.getId(), status, page, Math.min(size, 50));
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get order details")
    public OrderResponse getOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID orderId) {
        return orderService.getOrder(orderId, principal.getId(), principal.getRole());
    }

    @PostMapping("/{orderId}/cancel")
    @Operation(summary = "Cancel an order within the 48-hour cancellation window")
    public OrderResponse cancelOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID orderId,
            @RequestBody(required = false) @Valid CancelOrderRequest request) {
        String reason = request != null ? request.reason() : null;
        return orderService.cancelOrder(orderId, principal.getId(), principal.getRole(), reason);
    }

    @PostMapping("/{orderId}/return")
    @Operation(summary = "Request a return for a delivered order")
    public OrderResponse requestReturn(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID orderId,
            @RequestBody(required = false) @Valid CancelOrderRequest request) {
        String reason = request != null ? request.reason() : null;
        return orderService.requestReturn(orderId, principal.getId(), principal.getRole(), reason);
    }

    @PostMapping("/{orderId}/buy-again")
    @Operation(summary = "Add all items from a past order back into the cart")
    public CartResponse buyAgain(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID orderId) {
        return orderService.buyAgain(orderId, principal.getId(), principal.getRole());
    }
}
