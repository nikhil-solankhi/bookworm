package com.bookworm.engagement.service;

import com.bookworm.cart.dto.CartDtos.AddToCartRequest;
import com.bookworm.cart.dto.CartDtos.CartResponse;
import com.bookworm.cart.service.CartService;
import com.bookworm.catalog.entity.Book;
import com.bookworm.catalog.mapper.CatalogMapper;
import com.bookworm.catalog.service.CatalogService;
import com.bookworm.engagement.dto.EngagementDtos.WishlistResponse;
import com.bookworm.engagement.entity.Wishlist;
import com.bookworm.engagement.entity.WishlistItem;
import com.bookworm.engagement.repository.WishlistRepository;
import com.bookworm.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final CatalogService catalogService;
    private final UserService userService;
    private final CartService cartService;
    private final CatalogMapper catalogMapper;

    @Transactional
    public WishlistResponse getWishlist(UUID userId) {
        Wishlist wishlist = getOrCreateWishlist(userId);
        return toResponse(wishlist);
    }

    @Transactional
    public WishlistResponse addItem(UUID userId, UUID bookId) {
        Wishlist wishlist = getOrCreateWishlist(userId);
        Book book = catalogService.getBookEntity(bookId);

        boolean exists = wishlist.getItems().stream()
                .anyMatch(item -> item.getBook().getId().equals(bookId));
        if (!exists) {
            WishlistItem item = new WishlistItem();
            item.setWishlist(wishlist);
            item.setBook(book);
            wishlist.getItems().add(item);
            wishlist = wishlistRepository.save(wishlist);
            log.info("Added book {} to wishlist for user {}", bookId, userId);
        }
        return toResponse(wishlist);
    }

    @Transactional
    public WishlistResponse removeItem(UUID userId, UUID bookId) {
        Wishlist wishlist = getOrCreateWishlist(userId);
        wishlist.getItems().removeIf(item -> item.getBook().getId().equals(bookId));
        return toResponse(wishlistRepository.save(wishlist));
    }

    @Transactional
    public CartResponse moveToCart(UUID userId, UUID bookId) {
        removeItem(userId, bookId);
        return cartService.addItem(userId, null, new AddToCartRequest(bookId, 1));
    }

    private Wishlist getOrCreateWishlist(UUID userId) {
        return wishlistRepository.findByUserId(userId).orElseGet(() -> {
            Wishlist wishlist = new Wishlist();
            wishlist.setUser(userService.getUserEntity(userId));
            return wishlistRepository.save(wishlist);
        });
    }

    private WishlistResponse toResponse(Wishlist wishlist) {
        return new WishlistResponse(
                wishlist.getId(),
                wishlist.getItems().stream()
                        .map(item -> catalogMapper.toBookSummaryResponse(item.getBook()))
                        .toList()
        );
    }
}
