package com.bookworm.order.dto;

import com.bookworm.catalog.entity.BookFormat;
import com.bookworm.order.entity.OrderStatus;
import com.bookworm.payment.dto.PaymentDtos.PaymentResponse;
import com.bookworm.shipping.dto.ShippingDtos.ShipmentResponse;
import com.bookworm.user.dto.UserDtos.AddressRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class OrderDtos {

    private OrderDtos() {
    }

    public record CheckoutRequest(
            UUID savedAddressId,
            @Valid AddressRequest address,
            String couponCode,
            @Min(0) Integer redeemGiftPoints
    ) {
    }

    public record CancelOrderRequest(
            @Size(max = 500) String reason
    ) {
    }

    public record OrderItemResponse(
            UUID bookId,
            String bookTitle,
            String authorName,
            BookFormat bookFormat,
            String coverImageUrl,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal
    ) {
    }

    public record OrderResponse(
            UUID id,
            String orderNumber,
            OrderStatus status,
            BigDecimal subtotalAmount,
            BigDecimal taxAmount,
            BigDecimal shippingAmount,
            BigDecimal discountAmount,
            Integer giftPointsRedeemed,
            BigDecimal giftPointsDiscount,
            BigDecimal totalAmount,
            String couponCode,
            OffsetDateTime placedAt,
            OffsetDateTime cancellableUntil,
            boolean canCancel,
            AddressRequest shippingAddress,
            List<OrderItemResponse> items,
            PaymentResponse payment,
            ShipmentResponse shipment
    ) {
    }
}
