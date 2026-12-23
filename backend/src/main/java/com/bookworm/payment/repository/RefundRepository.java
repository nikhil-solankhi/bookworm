package com.bookworm.payment.repository;

import com.bookworm.payment.entity.Refund;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RefundRepository extends JpaRepository<Refund, UUID> {
    List<Refund> findAllByOrderId(UUID orderId);
}
