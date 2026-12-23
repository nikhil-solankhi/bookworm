package com.bookworm.engagement.controller;

import com.bookworm.cart.dto.CartDtos.CartResponse;
import com.bookworm.engagement.dto.EngagementDtos.WishlistItemRequest;
import com.bookworm.engagement.dto.EngagementDtos.WishlistResponse;
import com.bookworm.engagement.service.WishlistService;
import com.bookworm.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/wishlist")
@RequiredArgsConstructor
@Tag(name = "Wishlist", description = "Customer wishlist management")
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping
    @Operation(summary = "Get current user's wishlist")
    public WishlistResponse getWishlist(@AuthenticationPrincipal UserPrincipal principal) {
        return wishlistService.getWishlist(principal.getId());
    }

    @PostMapping("/items")
    @Operation(summary = "Add a book to wishlist")
    public WishlistResponse addItem(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody WishlistItemRequest request) {
        return wishlistService.addItem(principal.getId(), request.bookId());
    }

    @DeleteMapping("/items/{bookId}")
    @Operation(summary = "Remove a book from wishlist")
    public WishlistResponse removeItem(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID bookId) {
        return wishlistService.removeItem(principal.getId(), bookId);
    }

    @PostMapping("/items/{bookId}/move-to-cart")
    @Operation(summary = "Move a wishlist item into the active shopping cart")
    public CartResponse moveToCart(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID bookId) {
        return wishlistService.moveToCart(principal.getId(), bookId);
    }
}
