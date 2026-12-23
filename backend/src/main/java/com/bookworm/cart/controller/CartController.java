package com.bookworm.cart.controller;

import com.bookworm.cart.dto.CartDtos.AddToCartRequest;
import com.bookworm.cart.dto.CartDtos.ApplyCouponRequest;
import com.bookworm.cart.dto.CartDtos.CartResponse;
import com.bookworm.cart.dto.CartDtos.UpdateCartItemRequest;
import com.bookworm.cart.service.CartService;
import com.bookworm.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
@Tag(name = "Cart", description = "Shopping cart operations and coupon application")
public class CartController {

    private final CartService cartService;

    @GetMapping
    @Operation(summary = "Get active shopping cart for authenticated user or guest token")
    public CartResponse getCart(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestHeader(value = "X-Guest-Token", required = false) String guestToken) {
        return cartService.getCart(principal != null ? principal.getId() : null, guestToken);
    }

    @PostMapping("/items")
    @Operation(summary = "Add a book to the shopping cart")
    public CartResponse addItem(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestHeader(value = "X-Guest-Token", required = false) String guestToken,
            @Valid @RequestBody AddToCartRequest request) {
        return cartService.addItem(principal != null ? principal.getId() : null, guestToken, request);
    }

    @PatchMapping("/items/{bookId}")
    @Operation(summary = "Update item quantity in cart (0 removes item)")
    public CartResponse updateItemQuantity(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestHeader(value = "X-Guest-Token", required = false) String guestToken,
            @PathVariable UUID bookId,
            @Valid @RequestBody UpdateCartItemRequest request) {
        return cartService.updateItemQuantity(principal != null ? principal.getId() : null, guestToken, bookId, request.quantity());
    }

    @DeleteMapping("/items/{bookId}")
    @Operation(summary = "Remove an item from the cart")
    public CartResponse removeItem(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestHeader(value = "X-Guest-Token", required = false) String guestToken,
            @PathVariable UUID bookId) {
        return cartService.removeItem(principal != null ? principal.getId() : null, guestToken, bookId);
    }

    @PostMapping("/coupon")
    @Operation(summary = "Apply a coupon code to the cart")
    public CartResponse applyCoupon(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestHeader(value = "X-Guest-Token", required = false) String guestToken,
            @Valid @RequestBody ApplyCouponRequest request) {
        return cartService.applyCoupon(principal != null ? principal.getId() : null, guestToken, request.couponCode());
    }

    @DeleteMapping("/coupon")
    @Operation(summary = "Remove the applied coupon from the cart")
    public CartResponse removeCoupon(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestHeader(value = "X-Guest-Token", required = false) String guestToken) {
        return cartService.removeCoupon(principal != null ? principal.getId() : null, guestToken);
    }
}
