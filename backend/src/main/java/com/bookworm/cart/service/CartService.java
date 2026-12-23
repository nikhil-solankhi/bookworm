package com.bookworm.cart.service;

import com.bookworm.cart.dto.CartDtos.AddToCartRequest;
import com.bookworm.cart.dto.CartDtos.CartItemResponse;
import com.bookworm.cart.dto.CartDtos.CartResponse;
import com.bookworm.cart.entity.Cart;
import com.bookworm.cart.entity.CartItem;
import com.bookworm.cart.repository.CartRepository;
import com.bookworm.catalog.entity.Author;
import com.bookworm.catalog.entity.Book;
import com.bookworm.catalog.entity.Category;
import com.bookworm.catalog.entity.Store;
import com.bookworm.catalog.mapper.CatalogMapper;
import com.bookworm.catalog.service.CatalogService;
import com.bookworm.common.exception.BusinessException;
import com.bookworm.common.exception.ConflictException;
import com.bookworm.coupon.entity.Coupon;
import com.bookworm.coupon.service.CouponService;
import com.bookworm.user.entity.User;
import com.bookworm.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CatalogService catalogService;
    private final CouponService couponService;
    private final UserService userService;
    private final CatalogMapper catalogMapper;

    @Transactional
    public CartResponse getCart(UUID userId, String guestToken) {
        Cart cart = resolveOrCreateCart(userId, guestToken);
        return toCartResponse(cart);
    }

    @Transactional
    public CartResponse addItem(UUID userId, String guestToken, AddToCartRequest request) {
        Cart cart = resolveOrCreateCart(userId, guestToken);
        Book book = catalogService.getBookEntity(request.bookId());

        Optional<CartItem> existingOpt = cart.getItems().stream()
                .filter(i -> i.getBook().getId().equals(book.getId()))
                .findFirst();

        int newQty = existingOpt.map(i -> i.getQuantity() + request.quantity()).orElse(request.quantity());
        if (book.getStockQuantity() < newQty) {
            throw new ConflictException("OUT_OF_STOCK",
                    "Requested quantity " + newQty + " exceeds available stock (" + book.getStockQuantity() + ")");
        }

        if (existingOpt.isPresent()) {
            existingOpt.get().setQuantity(newQty);
        } else {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setBook(book);
            item.setQuantity(newQty);
            cart.getItems().add(item);
        }

        Cart saved = cartRepository.save(cart);
        log.info("Added book {} (qty {}) to cart {}", book.getId(), newQty, saved.getId());
        return toCartResponse(saved);
    }

    @Transactional
    public CartResponse updateItemQuantity(UUID userId, String guestToken, UUID bookId, int quantity) {
        Cart cart = resolveOrCreateCart(userId, guestToken);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getBook().getId().equals(bookId))
                .findFirst()
                .orElseThrow(() -> new BusinessException("CART_ITEM_NOT_FOUND", "Book not found in cart: " + bookId));

        if (quantity <= 0) {
            cart.getItems().remove(item);
        } else {
            Book book = item.getBook();
            if (book.getStockQuantity() < quantity) {
                throw new ConflictException("OUT_OF_STOCK", "Available stock is " + book.getStockQuantity());
            }
            item.setQuantity(quantity);
        }

        return toCartResponse(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse removeItem(UUID userId, String guestToken, UUID bookId) {
        Cart cart = resolveOrCreateCart(userId, guestToken);
        cart.getItems().removeIf(i -> i.getBook().getId().equals(bookId));
        return toCartResponse(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse applyCoupon(UUID userId, String guestToken, String couponCode) {
        Cart cart = resolveOrCreateCart(userId, guestToken);
        BigDecimal subtotal = calculateSubtotal(cart);
        Coupon coupon = couponService.getValidCoupon(couponCode, subtotal);
        cart.setAppliedCouponCode(coupon.getCode());
        return toCartResponse(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse removeCoupon(UUID userId, String guestToken) {
        Cart cart = resolveOrCreateCart(userId, guestToken);
        cart.setAppliedCouponCode(null);
        return toCartResponse(cartRepository.save(cart));
    }

    @Transactional
    public void mergeGuestCartIntoUser(String guestToken, UUID userId) {
        if (!StringUtils.hasText(guestToken)) {
            return;
        }
        Optional<Cart> guestCartOpt = cartRepository.findByGuestToken(guestToken);
        if (guestCartOpt.isEmpty()) {
            return;
        }
        Cart guestCart = guestCartOpt.get();
        Cart userCart = resolveOrCreateCart(userId, null);
        for (CartItem guestItem : guestCart.getItems()) {
            Optional<CartItem> existing = userCart.getItems().stream()
                    .filter(i -> i.getBook().getId().equals(guestItem.getBook().getId()))
                    .findFirst();
            if (existing.isPresent()) {
                int mergedQty = Math.min(existing.get().getQuantity() + guestItem.getQuantity(),
                        guestItem.getBook().getStockQuantity());
                existing.get().setQuantity(mergedQty);
            } else {
                CartItem copy = new CartItem();
                copy.setCart(userCart);
                copy.setBook(guestItem.getBook());
                copy.setQuantity(guestItem.getQuantity());
                userCart.getItems().add(copy);
            }
        }
        if (userCart.getAppliedCouponCode() == null && guestCart.getAppliedCouponCode() != null) {
            userCart.setAppliedCouponCode(guestCart.getAppliedCouponCode());
        }
        cartRepository.save(userCart);
        cartRepository.delete(guestCart);
        log.info("Merged guest cart {} into user cart {}", guestToken, userCart.getId());
    }

    @Transactional
    public void clearCart(Cart cart) {
        cart.getItems().clear();
        cart.setAppliedCouponCode(null);
        cartRepository.save(cart);
    }

    @Transactional
    public Cart resolveOrCreateCart(UUID userId, String guestToken) {
        if (userId != null) {
            return cartRepository.findByUserId(userId).orElseGet(() -> {
                Cart cart = new Cart();
                User user = userService.getUserEntity(userId);
                cart.setUser(user);
                return cartRepository.save(cart);
            });
        }
        if (!StringUtils.hasText(guestToken)) {
            throw new BusinessException("CART_IDENTITY_REQUIRED",
                    "Provide an Authorization Bearer token or X-Guest-Token header");
        }
        return cartRepository.findByGuestToken(guestToken).orElseGet(() -> {
            Cart cart = new Cart();
            cart.setGuestToken(guestToken);
            return cartRepository.save(cart);
        });
    }

    public CartResponse toCartResponse(Cart cart) {
        Store store = catalogService.getDefaultStore();
        List<CartItemResponse> itemResponses = cart.getItems().stream().map(ci -> {
            Book b = ci.getBook();
            String authorName = b.getAuthors().stream().map(Author::getName).findFirst().orElse("Unknown Author");
            List<String> categoryNames = b.getCategories().stream().map(Category::getName).toList();
            BigDecimal lineTotal = b.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity()));
            return new CartItemResponse(
                    b.getId(),
                    b.getTitle(),
                    authorName,
                    b.getShortDescription(),
                    b.getFormat(),
                    categoryNames,
                    b.getPrice(),
                    ci.getQuantity(),
                    lineTotal,
                    catalogMapper.formatDeliveryEstimate(b.getDeliveryDays()),
                    b.getCoverImageUrl(),
                    b.getCoverThemeColor()
            );
        }).toList();

        BigDecimal subtotal = calculateSubtotal(cart);
        BigDecimal tax = subtotal.multiply(store.getTaxRate()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal shipping = subtotal.compareTo(BigDecimal.ZERO) == 0
                || subtotal.compareTo(store.getFreeDeliveryThreshold()) >= 0
                ? BigDecimal.ZERO
                : store.getDefaultShippingFee();

        BigDecimal discount = BigDecimal.ZERO;
        String activeCoupon = cart.getAppliedCouponCode();
        if (StringUtils.hasText(activeCoupon) && subtotal.compareTo(BigDecimal.ZERO) > 0) {
            try {
                Coupon coupon = couponService.getValidCoupon(activeCoupon, subtotal);
                discount = couponService.calculateDiscount(coupon, subtotal);
            } catch (BusinessException ex) {
                activeCoupon = null;
            }
        }

        BigDecimal total = subtotal.add(tax).add(shipping).subtract(discount).max(BigDecimal.ZERO);
        int totalQty = cart.getItems().stream().mapToInt(CartItem::getQuantity).sum();

        return new CartResponse(
                cart.getId(),
                totalQty,
                itemResponses,
                subtotal,
                tax,
                shipping,
                activeCoupon,
                discount,
                total
        );
    }

    private BigDecimal calculateSubtotal(Cart cart) {
        return cart.getItems().stream()
                .map(i -> i.getBook().getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
