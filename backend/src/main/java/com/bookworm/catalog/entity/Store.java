package com.bookworm.catalog.entity;

import com.bookworm.common.audit.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "stores")
@SQLRestriction("is_deleted = false")
public class Store extends AuditableEntity {

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "currency", nullable = false, length = 10)
    private String currency = "INR";

    @Column(name = "tax_rate", nullable = false, precision = 5, scale = 4)
    private BigDecimal taxRate = new BigDecimal("0.1200");

    @Column(name = "default_shipping_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal defaultShippingFee = BigDecimal.ZERO;

    @Column(name = "free_delivery_threshold", nullable = false, precision = 10, scale = 2)
    private BigDecimal freeDeliveryThreshold = BigDecimal.ZERO;

    @Column(name = "cancellation_window_hours", nullable = false)
    private Integer cancellationWindowHours = 48;
}
