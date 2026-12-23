package com.bookworm.coupon.repository;

import com.bookworm.coupon.entity.CouponUsage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CouponUsageRepository extends JpaRepository<CouponUsage, UUID> {
    boolean existsByCouponIdAndUserId(UUID couponId, UUID userId);
}
