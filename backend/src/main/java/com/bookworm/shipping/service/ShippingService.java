package com.bookworm.shipping.service;

import com.bookworm.catalog.entity.Store;
import com.bookworm.catalog.service.CatalogService;
import com.bookworm.common.exception.BusinessException;
import com.bookworm.common.exception.ResourceNotFoundException;
import com.bookworm.order.entity.Order;
import com.bookworm.order.entity.OrderStatus;
import com.bookworm.order.repository.OrderRepository;
import com.bookworm.shipping.dto.ShippingDtos.ShipmentEventResponse;
import com.bookworm.shipping.dto.ShippingDtos.ShipmentResponse;
import com.bookworm.shipping.dto.ShippingDtos.ShippingQuoteResponse;
import com.bookworm.shipping.dto.ShippingDtos.UpdateShipmentStatusRequest;
import com.bookworm.shipping.entity.Shipment;
import com.bookworm.shipping.entity.ShipmentEvent;
import com.bookworm.shipping.entity.ShipmentStatus;
import com.bookworm.shipping.repository.ShipmentRepository;
import com.bookworm.user.entity.UserRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShippingService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("EEE, dd MMM", Locale.ENGLISH);

    private final ShipmentRepository shipmentRepository;
    private final OrderRepository orderRepository;
    private final CatalogService catalogService;

    @Transactional(readOnly = true)
    public ShippingQuoteResponse calculateQuote(String pinCode, BigDecimal subtotal) {
        Store store = catalogService.getDefaultStore();
        BigDecimal fee = subtotal.compareTo(store.getFreeDeliveryThreshold()) >= 0
                ? BigDecimal.ZERO
                : store.getDefaultShippingFee();
        int transitDays = (pinCode != null && pinCode.startsWith("56")) ? 3 : 4;
        LocalDate eta = LocalDate.now().plusDays(transitDays);
        return new ShippingQuoteResponse(fee, eta, "Delivery by " + eta.format(DATE_FORMATTER));
    }

    @Transactional
    public Shipment createShipmentForOrder(Order order) {
        return shipmentRepository.findByOrderId(order.getId()).orElseGet(() -> {
            Shipment shipment = new Shipment();
            shipment.setOrder(order);
            shipment.setTrackingNumber("BWX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            shipment.setCarrier("BookWorm Express");
            shipment.setStatus(ShipmentStatus.LABEL_CREATED);
            shipment.setShippingFee(order.getShippingAmount());
            shipment.setEstimatedDeliveryDate(LocalDate.now().plusDays(4));

            ShipmentEvent event = new ShipmentEvent();
            event.setShipment(shipment);
            event.setStatus(ShipmentStatus.LABEL_CREATED);
            event.setLocation("Bengaluru Fulfillment Center");
            event.setDescription("Shipping label created and order queued for dispatch");
            shipment.getEvents().add(event);

            Shipment saved = shipmentRepository.save(shipment);
            log.info("Created shipment {} for order {}", saved.getTrackingNumber(), order.getOrderNumber());
            return saved;
        });
    }

    @Transactional(readOnly = true)
    public ShipmentResponse trackByOrder(UUID orderId, UUID actorUserId, UserRole actorRole) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        if (!order.getUser().getId().equals(actorUserId) && actorRole != UserRole.ADMIN) {
            throw new BusinessException("FORBIDDEN", "Not authorized to view shipment", HttpStatus.FORBIDDEN);
        }
        Shipment shipment = shipmentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment for order", orderId));
        return toResponse(shipment);
    }

    @Transactional
    public ShipmentResponse updateStatus(UUID shipmentId, UpdateShipmentStatusRequest request) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", shipmentId));
        shipment.setStatus(request.status());
        if (request.status() == ShipmentStatus.IN_TRANSIT && shipment.getShippedAt() == null) {
            shipment.setShippedAt(OffsetDateTime.now());
            shipment.getOrder().setStatus(OrderStatus.SHIPPED);
        } else if (request.status() == ShipmentStatus.DELIVERED) {
            shipment.setDeliveredAt(OffsetDateTime.now());
            shipment.getOrder().setStatus(OrderStatus.DELIVERED);
        }

        ShipmentEvent event = new ShipmentEvent();
        event.setShipment(shipment);
        event.setStatus(request.status());
        event.setLocation(request.location());
        event.setDescription(request.description());
        shipment.getEvents().add(event);

        return toResponse(shipmentRepository.save(shipment));
    }

    @Transactional
    public void cancelShipment(UUID orderId, String reason) {
        shipmentRepository.findByOrderId(orderId).ifPresent(shipment -> {
            shipment.setStatus(ShipmentStatus.CANCELLED);
            ShipmentEvent event = new ShipmentEvent();
            event.setShipment(shipment);
            event.setStatus(ShipmentStatus.CANCELLED);
            event.setLocation("System");
            event.setDescription(reason != null ? reason : "Shipment cancelled due to order cancellation");
            shipment.getEvents().add(event);
            shipmentRepository.save(shipment);
        });
    }

    @Transactional
    public void initiateReturnShipment(UUID orderId, String reason) {
        shipmentRepository.findByOrderId(orderId).ifPresent(shipment -> {
            shipment.setStatus(ShipmentStatus.RETURN_REQUESTED);
            ShipmentEvent event = new ShipmentEvent();
            event.setShipment(shipment);
            event.setStatus(ShipmentStatus.RETURN_REQUESTED);
            event.setLocation("Customer Address");
            event.setDescription("Return pickup scheduled: " + reason);
            shipment.getEvents().add(event);
            shipmentRepository.save(shipment);
        });
    }

    public ShipmentResponse toResponse(Shipment s) {
        return new ShipmentResponse(
                s.getId(),
                s.getOrder().getId(),
                s.getTrackingNumber(),
                s.getCarrier(),
                s.getStatus(),
                s.getShippingFee(),
                s.getEstimatedDeliveryDate(),
                "Delivery by " + s.getEstimatedDeliveryDate().format(DATE_FORMATTER),
                s.getEvents().stream().map(e -> new ShipmentEventResponse(
                        e.getStatus(),
                        e.getLocation(),
                        e.getDescription(),
                        e.getOccurredAt()
                )).toList()
        );
    }
}
