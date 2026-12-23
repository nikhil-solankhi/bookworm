package com.bookworm.order.service;

import com.bookworm.cart.dto.CartDtos.AddToCartRequest;
import com.bookworm.cart.dto.CartDtos.CartResponse;
import com.bookworm.cart.entity.Cart;
import com.bookworm.cart.entity.CartItem;
import com.bookworm.cart.service.CartService;
import com.bookworm.catalog.entity.Author;
import com.bookworm.catalog.entity.Book;
import com.bookworm.catalog.entity.Store;
import com.bookworm.catalog.repository.BookRepository;
import com.bookworm.catalog.service.CatalogService;
import com.bookworm.common.dto.PagedResponse;
import com.bookworm.common.exception.BusinessException;
import com.bookworm.common.exception.ConflictException;
import com.bookworm.common.exception.ResourceNotFoundException;
import com.bookworm.coupon.entity.Coupon;
import com.bookworm.coupon.service.CouponService;
import com.bookworm.order.dto.OrderDtos.CheckoutRequest;
import com.bookworm.order.dto.OrderDtos.OrderItemResponse;
import com.bookworm.order.dto.OrderDtos.OrderResponse;
import com.bookworm.order.entity.Order;
import com.bookworm.order.entity.OrderItem;
import com.bookworm.order.entity.OrderStatus;
import com.bookworm.order.repository.OrderRepository;
import com.bookworm.payment.repository.PaymentRepository;
import com.bookworm.payment.service.PaymentService;
import com.bookworm.shipping.repository.ShipmentRepository;
import com.bookworm.shipping.service.ShippingService;
import com.bookworm.user.dto.UserDtos.AddressRequest;
import com.bookworm.user.entity.User;
import com.bookworm.user.entity.UserAddress;
import com.bookworm.user.entity.UserRole;
import com.bookworm.user.entity.WalletTransaction;
import com.bookworm.user.repository.UserAddressRepository;
import com.bookworm.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private static final int CANCELLATION_WINDOW_HOURS = 48;

    private final OrderRepository orderRepository;
    private final UserAddressRepository addressRepository;
    private final BookRepository bookRepository;
    private final PaymentRepository paymentRepository;
    private final ShipmentRepository shipmentRepository;
    private final CartService cartService;
    private final CatalogService catalogService;
    private final CouponService couponService;
    private final UserService userService;
    private final PaymentService paymentService;
    private final ShippingService shippingService;

    @Transactional
    public OrderResponse checkout(UUID userId, CheckoutRequest request) {
        User user = userService.getUserEntity(userId);
        Cart cart = cartService.resolveOrCreateCart(userId, null);
        if (cart.getItems().isEmpty()) {
            throw new BusinessException("EMPTY_CART", "Cannot checkout with an empty shopping cart");
        }

        AddressRequest shippingAddress = resolveAddress(userId, request);
        Store store = catalogService.getDefaultStore();

        Order order = new Order();
        order.setOrderNumber("BW-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
        order.setUser(user);
        order.setStore(store);
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setPlacedAt(OffsetDateTime.now());

        order.setShippingFirstName(shippingAddress.firstName());
        order.setShippingLastName(shippingAddress.lastName());
        order.setShippingEmail(shippingAddress.email());
        order.setShippingPhone(shippingAddress.phone());
        order.setShippingAddressLine(shippingAddress.addressLine());
        order.setShippingCity(shippingAddress.city());
        order.setShippingState(shippingAddress.state());
        order.setShippingPinCode(shippingAddress.pinCode());
        order.setShippingCountry(shippingAddress.country());

        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem cartItem : cart.getItems()) {
            Book book = cartItem.getBook();
            if (book.getStockQuantity() < cartItem.getQuantity()) {
                throw new ConflictException("OUT_OF_STOCK", "Insufficient stock for " + book.getTitle());
            }
            book.setStockQuantity(book.getStockQuantity() - cartItem.getQuantity());
            bookRepository.save(book);

            BigDecimal lineTotal = book.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            subtotal = subtotal.add(lineTotal);

            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setBook(book);
            oi.setBookTitle(book.getTitle());
            oi.setAuthorName(book.getAuthors().stream().map(Author::getName).findFirst().orElse("Unknown Author"));
            oi.setBookFormat(book.getFormat());
            oi.setCoverImageUrl(book.getCoverImageUrl());
            oi.setQuantity(cartItem.getQuantity());
            oi.setUnitPrice(book.getPrice());
            oi.setLineTotal(lineTotal);
            order.getItems().add(oi);
        }

        BigDecimal tax = subtotal.multiply(store.getTaxRate()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal shipping = subtotal.compareTo(store.getFreeDeliveryThreshold()) >= 0
                ? BigDecimal.ZERO
                : store.getDefaultShippingFee();

        String couponCode = StringUtils.hasText(request.couponCode()) ? request.couponCode() : cart.getAppliedCouponCode();
        BigDecimal couponDiscount = BigDecimal.ZERO;
        Coupon appliedCoupon = null;
        if (StringUtils.hasText(couponCode)) {
            appliedCoupon = couponService.getValidCoupon(couponCode, subtotal);
            couponDiscount = couponService.calculateDiscount(appliedCoupon, subtotal);
            order.setCoupon(appliedCoupon);
            order.setCouponCode(appliedCoupon.getCode());
        }

        int pointsToRedeem = request.redeemGiftPoints() != null ? request.redeemGiftPoints() : 0;
        BigDecimal pointsDiscount = BigDecimal.ZERO;
        if (pointsToRedeem > 0) {
            BigDecimal maxRedeemable = subtotal.add(tax).add(shipping).subtract(couponDiscount).max(BigDecimal.ZERO);
            int cappedPoints = Math.min(pointsToRedeem, maxRedeemable.intValue());
            if (cappedPoints > 0) {
                pointsDiscount = BigDecimal.valueOf(cappedPoints);
                pointsToRedeem = cappedPoints;
            } else {
                pointsToRedeem = 0;
            }
        }

        BigDecimal total = subtotal.add(tax).add(shipping)
                .subtract(couponDiscount)
                .subtract(pointsDiscount)
                .max(BigDecimal.ZERO);

        order.setSubtotalAmount(subtotal);
        order.setTaxAmount(tax);
        order.setShippingAmount(shipping);
        order.setDiscountAmount(couponDiscount);
        order.setGiftPointsRedeemed(pointsToRedeem);
        order.setGiftPointsDiscount(pointsDiscount);
        order.setTotalAmount(total);

        Order saved = orderRepository.save(order);
        if (appliedCoupon != null) {
            couponService.recordUsage(appliedCoupon, user, saved, couponDiscount);
        }
        if (pointsToRedeem > 0) {
            userService.redeemGiftPoints(user, pointsToRedeem, saved.getId());
        }

        cartService.clearCart(cart);
        log.info("Order {} placed by user {} with total {}", saved.getOrderNumber(), userId, total);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PagedResponse<OrderResponse> listOrders(UUID userId, OrderStatus status, int page, int size) {
        Page<Order> orders = status == null
                ? orderRepository.findByUserIdOrderByPlacedAtDesc(userId, PageRequest.of(page, size))
                : orderRepository.findByUserIdAndStatusOrderByPlacedAtDesc(userId, status, PageRequest.of(page, size));
        return PagedResponse.from(orders, this::toResponse);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(UUID orderId, UUID actorUserId, UserRole actorRole) {
        Order order = getAuthorizedOrder(orderId, actorUserId, actorRole);
        return toResponse(order);
    }

    @Transactional
    public OrderResponse cancelOrder(UUID orderId, UUID actorUserId, UserRole actorRole, String reason) {
        Order order = getAuthorizedOrder(orderId, actorUserId, actorRole);

        if (order.getStatus() == OrderStatus.CANCELLED || order.getStatus() == OrderStatus.REFUNDED) {
            throw new BusinessException("ORDER_ALREADY_CANCELLED", "Order is already cancelled");
        }
        if (order.getStatus() == OrderStatus.DELIVERED || order.getStatus() == OrderStatus.RETURNED) {
            throw new BusinessException("CANNOT_CANCEL_DELIVERED", "Delivered orders must use the return flow");
        }

        OffsetDateTime deadline = order.getPlacedAt().plusHours(CANCELLATION_WINDOW_HOURS);
        if (OffsetDateTime.now().isAfter(deadline)) {
            throw new BusinessException("CANCELLATION_WINDOW_EXPIRED",
                    "Orders can only be cancelled within 48 hours of placement");
        }

        for (OrderItem item : order.getItems()) {
            Book book = item.getBook();
            book.setStockQuantity(book.getStockQuantity() + item.getQuantity());
            bookRepository.save(book);
        }

        if (order.getGiftPointsRedeemed() > 0) {
            userService.creditGiftPoints(order.getUser(), order.getGiftPointsRedeemed(), order.getId(),
                    WalletTransaction.TransactionType.REFUND,
                    "Refunded points for cancelled order " + order.getOrderNumber());
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(OffsetDateTime.now());
        order.setCancellationReason(StringUtils.hasText(reason) ? reason : "Cancelled by customer within 48 hours");
        orderRepository.save(order);

        shippingService.cancelShipment(order.getId(), order.getCancellationReason());
        var refund = paymentService.refundOrderPayment(order, order.getTotalAmount(), order.getCancellationReason());
        if (refund != null) {
            order.setStatus(OrderStatus.REFUNDED);
            orderRepository.save(order);
        }

        log.info("Order {} cancelled successfully", order.getOrderNumber());
        return toResponse(order);
    }

    @Transactional
    public OrderResponse requestReturn(UUID orderId, UUID actorUserId, UserRole actorRole, String reason) {
        Order order = getAuthorizedOrder(orderId, actorUserId, actorRole);
        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new BusinessException("RETURN_NOT_ELIGIBLE", "Only delivered orders can be returned");
        }
        order.setStatus(OrderStatus.RETURN_REQUESTED);
        order.setCancellationReason(reason);
        orderRepository.save(order);
        shippingService.initiateReturnShipment(order.getId(), reason);
        return toResponse(order);
    }

    @Transactional
    public CartResponse buyAgain(UUID orderId, UUID actorUserId, UserRole actorRole) {
        Order order = getAuthorizedOrder(orderId, actorUserId, actorRole);
        CartResponse latestCart = null;
        for (OrderItem item : order.getItems()) {
            latestCart = cartService.addItem(actorUserId, null,
                    new AddToCartRequest(item.getBook().getId(), item.getQuantity()));
        }
        return latestCart != null ? latestCart : cartService.getCart(actorUserId, null);
    }

    private Order getAuthorizedOrder(UUID orderId, UUID actorUserId, UserRole actorRole) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        if (!order.getUser().getId().equals(actorUserId) && actorRole != UserRole.ADMIN) {
            throw new BusinessException("FORBIDDEN", "Not authorized to access this order", HttpStatus.FORBIDDEN);
        }
        return order;
    }

    private AddressRequest resolveAddress(UUID userId, CheckoutRequest request) {
        if (request.savedAddressId() != null) {
            UserAddress saved = addressRepository.findByIdAndUserId(request.savedAddressId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Address", request.savedAddressId()));
            return new AddressRequest(
                    saved.getFirstName(), saved.getLastName(), saved.getEmail(), saved.getPhone(),
                    saved.getAddressLine(), saved.getCity(), saved.getState(), saved.getPinCode(),
                    saved.getCountry(), saved.isDefaultAddress()
            );
        }
        if (request.address() == null) {
            throw new BusinessException("ADDRESS_REQUIRED", "Delivery address or savedAddressId is required",
                    HttpStatus.BAD_REQUEST);
        }
        return request.address();
    }

    public OrderResponse toResponse(Order o) {
        OffsetDateTime cancellableUntil = o.getPlacedAt().plusHours(CANCELLATION_WINDOW_HOURS);
        boolean canCancel = (o.getStatus() == OrderStatus.PENDING_PAYMENT
                || o.getStatus() == OrderStatus.CONFIRMED
                || o.getStatus() == OrderStatus.PROCESSING)
                && OffsetDateTime.now().isBefore(cancellableUntil);

        AddressRequest shippingAddress = new AddressRequest(
                o.getShippingFirstName(), o.getShippingLastName(), o.getShippingEmail(),
                o.getShippingPhone(), o.getShippingAddressLine(), o.getShippingCity(),
                o.getShippingState(), o.getShippingPinCode(), o.getShippingCountry(), false
        );

        var paymentOpt = paymentRepository.findTopByOrderIdOrderByCreatedAtDesc(o.getId())
                .map(paymentService::toResponse)
                .orElse(null);

        var shipmentOpt = shipmentRepository.findByOrderId(o.getId())
                .map(shippingService::toResponse)
                .orElse(null);

        return new OrderResponse(
                o.getId(),
                o.getOrderNumber(),
                o.getStatus(),
                o.getSubtotalAmount(),
                o.getTaxAmount(),
                o.getShippingAmount(),
                o.getDiscountAmount(),
                o.getGiftPointsRedeemed(),
                o.getGiftPointsDiscount(),
                o.getTotalAmount(),
                o.getCouponCode(),
                o.getPlacedAt(),
                cancellableUntil,
                canCancel,
                shippingAddress,
                o.getItems().stream().map(oi -> new OrderItemResponse(
                        oi.getBook().getId(),
                        oi.getBookTitle(),
                        oi.getAuthorName(),
                        oi.getBookFormat(),
                        oi.getCoverImageUrl(),
                        oi.getQuantity(),
                        oi.getUnitPrice(),
                        oi.getLineTotal()
                )).toList(),
                paymentOpt,
                shipmentOpt
        );
    }
}
