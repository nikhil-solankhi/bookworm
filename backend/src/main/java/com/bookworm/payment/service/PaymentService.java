package com.bookworm.payment.service;

import com.bookworm.catalog.entity.Book;
import com.bookworm.catalog.repository.BookRepository;
import com.bookworm.common.exception.BusinessException;
import com.bookworm.common.exception.ResourceNotFoundException;
import com.bookworm.order.entity.Order;
import com.bookworm.order.entity.OrderItem;
import com.bookworm.order.entity.OrderStatus;
import com.bookworm.order.repository.OrderRepository;
import com.bookworm.payment.dto.PaymentDtos.PaymentRequest;
import com.bookworm.payment.dto.PaymentDtos.PaymentResponse;
import com.bookworm.payment.dto.PaymentDtos.RefundRequest;
import com.bookworm.payment.dto.PaymentDtos.RefundResponse;
import com.bookworm.payment.entity.Payment;
import com.bookworm.payment.entity.PaymentMethod;
import com.bookworm.payment.entity.PaymentStatus;
import com.bookworm.payment.entity.Refund;
import com.bookworm.payment.entity.RefundStatus;
import com.bookworm.payment.repository.PaymentRepository;
import com.bookworm.payment.repository.RefundRepository;
import com.bookworm.shipping.service.ShippingService;
import com.bookworm.user.entity.UserRole;
import com.bookworm.user.entity.WalletTransaction;
import com.bookworm.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final RefundRepository refundRepository;
    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    private final UserService userService;
    private final ShippingService shippingService;

    @Transactional
    public PaymentResponse processPayment(UUID actorUserId, UserRole actorRole, PaymentRequest request) {
        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order", request.orderId()));

        if (!order.getUser().getId().equals(actorUserId) && actorRole != UserRole.ADMIN) {
            throw new BusinessException("FORBIDDEN", "Not authorized to pay for this order", HttpStatus.FORBIDDEN);
        }
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT && order.getStatus() != OrderStatus.PAYMENT_FAILED) {
            throw new BusinessException("INVALID_ORDER_STATE",
                    "Order is already in status: " + order.getStatus());
        }

        validateMethodPayload(request);
        String maskedAccount = maskPaymentAccount(request);

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setTransactionReference("TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase());
        payment.setPaymentMethod(request.paymentMethod());
        payment.setAmount(order.getTotalAmount());
        payment.setCurrency("INR");
        payment.setStatus(PaymentStatus.SUCCEEDED);
        payment.setMaskedAccount(maskedAccount);
        payment.setPaidAt(OffsetDateTime.now());

        Payment saved = paymentRepository.save(payment);

        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);

        for (OrderItem item : order.getItems()) {
            Book book = item.getBook();
            book.setSoldCount(book.getSoldCount() + item.getQuantity());
            bookRepository.save(book);
        }

        int earnedPoints = order.getTotalAmount().intValue() / 20;
        if (earnedPoints > 0) {
            userService.creditGiftPoints(order.getUser(), earnedPoints, order.getId(),
                    WalletTransaction.TransactionType.EARN,
                    "Earned from order " + order.getOrderNumber());
        }

        shippingService.createShipmentForOrder(order);
        log.info("Payment {} succeeded for order {} via {}", saved.getTransactionReference(),
                order.getOrderNumber(), request.paymentMethod());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByOrder(UUID orderId, UUID actorUserId, UserRole actorRole) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        if (!order.getUser().getId().equals(actorUserId) && actorRole != UserRole.ADMIN) {
            throw new BusinessException("FORBIDDEN", "Not authorized to view payment", HttpStatus.FORBIDDEN);
        }
        Payment payment = paymentRepository.findTopByOrderIdOrderByCreatedAtDesc(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment for order", orderId));
        return toResponse(payment);
    }

    @Transactional
    public RefundResponse refundOrderPayment(Order order, BigDecimal amount, String reason) {
        Payment payment = paymentRepository.findTopByOrderIdOrderByCreatedAtDesc(order.getId())
                .orElse(null);
        if (payment == null || payment.getStatus() != PaymentStatus.SUCCEEDED) {
            return null;
        }
        return createRefund(payment, amount, reason);
    }

    @Transactional
    public RefundResponse processRefund(UUID paymentId, RefundRequest request) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));
        return createRefund(payment, request.amount(), request.reason());
    }

    private RefundResponse createRefund(Payment payment, BigDecimal amount, String reason) {
        if (amount.compareTo(payment.getAmount()) > 0) {
            throw new BusinessException("INVALID_REFUND_AMOUNT", "Refund amount exceeds captured payment");
        }
        Refund refund = new Refund();
        refund.setPayment(payment);
        refund.setOrder(payment.getOrder());
        refund.setRefundReference("REF-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase());
        refund.setAmount(amount);
        refund.setStatus(RefundStatus.PROCESSED);
        refund.setReason(reason);
        refund.setProcessedAt(OffsetDateTime.now());
        Refund saved = refundRepository.save(refund);

        payment.setStatus(PaymentStatus.REFUNDED);
        paymentRepository.save(payment);
        log.info("Processed refund {} for order {}", saved.getRefundReference(), payment.getOrder().getOrderNumber());

        return new RefundResponse(
                saved.getId(),
                payment.getId(),
                payment.getOrder().getId(),
                saved.getRefundReference(),
                saved.getAmount(),
                saved.getStatus(),
                saved.getReason(),
                saved.getProcessedAt()
        );
    }

    public PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(
                p.getId(),
                p.getOrder().getId(),
                p.getTransactionReference(),
                p.getPaymentMethod(),
                p.getAmount(),
                p.getCurrency(),
                p.getStatus(),
                p.getMaskedAccount(),
                p.getPaidAt()
        );
    }

    private void validateMethodPayload(PaymentRequest request) {
        if (request.paymentMethod() == PaymentMethod.CREDIT_CARD || request.paymentMethod() == PaymentMethod.DEBIT_CARD) {
            if (!StringUtils.hasText(request.cardNumber()) || !StringUtils.hasText(request.cardHolderName())
                    || !StringUtils.hasText(request.expiry()) || !StringUtils.hasText(request.cvv())) {
                throw new BusinessException("INVALID_CARD_DETAILS",
                        "Card number, name on card, expiry, and CVV are required", HttpStatus.BAD_REQUEST);
            }
        } else if (request.paymentMethod() == PaymentMethod.UPI) {
            if (!StringUtils.hasText(request.upiId()) || !request.upiId().contains("@")) {
                throw new BusinessException("INVALID_UPI_ID", "A valid UPI ID (e.g., name@upi) is required", HttpStatus.BAD_REQUEST);
            }
        }
    }

    private String maskPaymentAccount(PaymentRequest request) {
        return switch (request.paymentMethod()) {
            case CREDIT_CARD, DEBIT_CARD -> {
                String digits = request.cardNumber().replaceAll("\\D", "");
                String last4 = digits.length() >= 4 ? digits.substring(digits.length() - 4) : "0000";
                yield "XXXX-XXXX-XXXX-" + last4;
            }
            case UPI -> request.upiId();
            case WALLET -> "BookWorm Wallet";
        };
    }
}
