package com.bookworm.shipping.entity;

public enum ShipmentStatus {
    LABEL_CREATED,
    PACKED,
    IN_TRANSIT,
    OUT_FOR_DELIVERY,
    DELIVERED,
    CANCELLED,
    RETURN_REQUESTED,
    RETURNED
}
