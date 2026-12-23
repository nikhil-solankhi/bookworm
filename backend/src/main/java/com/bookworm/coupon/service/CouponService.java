package com.bookworm.coupon.service;

import com.bookworm.common.exception.BusinessException;
import com.bookworm.common.exception.ConflictException;
import com.bookworm.coupon.dto.CouponDtos.CouponResponse;
import com.bookworm.coupon.dto.CouponDtos.CouponValidationResponse;
import com.bookworm.coupon.dto.CouponDtos.CreateCouponRequest;
import com.bookworm.coupon.entity.Coupon;
import com.bookworm.coupon.entity.CouponUsage;
import com.bookworm.coupon.entity.DiscountType;
import com.bookworm.coupon.repository.CouponRepository;
import com.bookworm.coupon.repository.CouponUsageRepository;
import com.bookworm.order.entity.Order;
import com.bookworm.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;
    private final CouponUsageRepository couponUsageRepository;

    @Transactional(readOnly = true)
    public List<CouponResponse> listActiveCoupons() {
        OffsetDateTime now = OffsetDateTime.now();
        return couponRepository.findAllByActiveTrue().stream()
                .filter(c -> !now.isBefore(c.getValidFrom()) && !now.isAfter(c.getValidUntil()))
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CouponResponse createCoupon(CreateCouponRequest request) {
        String normalizedCode = request.code().trim().toUpperCase();
        if (couponRepository.findByCodeIgnoreCase(normalizedCode).isPresent()) {
            throw new ConflictException("COUPON_EXISTS", "Coupon already exists: " + normalizedCode);
        }
        Coupon coupon = new Coupon();
        coupon.setCode(normalizedCode);
        coupon.setDescription(request.description());
        coupon.setDiscountType(request.discountType());
        coupon.setDiscountValue(request.discountValue());
        coupon.setMinOrderAmount(request.minOrderAmount() != null ? request.minOrderAmount() : BigDecimal.ZERO);
        coupon.setMaxDiscountAmount(request.maxDiscountAmount());
        coupon.setValidFrom(request.validFrom());
        coupon.setValidUntil(request.validUntil());
        coupon.setMaxUsage(request.maxUsage());
        coupon.setActive(true);
        return toResponse(couponRepository.save(coupon));
    }

    @Transactional(readOnly = true)
    public CouponValidationResponse validateCoupon(String code, BigDecimal subtotal) {
        try {
            Coupon coupon = getValidCoupon(code, subtotal);
            BigDecimal discount = calculateDiscount(coupon, subtotal);
            return new CouponValidationResponse(true, coupon.getCode(), discount, "Coupon applied successfully");
        } catch (BusinessException ex) {
            return new CouponValidationResponse(false, code.trim().toUpperCase(), BigDecimal.ZERO, ex.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public Coupon getValidCoupon(String code, BigDecimal subtotal) {
        Coupon coupon = couponRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new BusinessException("COUPON_INVALID", "Invalid coupon code: " + code));
        OffsetDateTime now = OffsetDateTime.now();
        if (!coupon.isActive() || now.isBefore(coupon.getValidFrom()) || now.isAfter(coupon.getValidUntil())) {
            throw new BusinessException("COUPON_EXPIRED", "Coupon is inactive or expired: " + coupon.getCode());
        }
        if (coupon.getMaxUsage() != null && coupon.getUsageCount() >= coupon.getMaxUsage()) {
            throw new BusinessException("COUPON_LIMIT_REACHED", "Coupon usage limit reached");
        }
        if (subtotal.compareTo(coupon.getMinOrderAmount()) < 0) {
            throw new BusinessException("COUPON_MIN_ORDER",
                    "Minimum order amount of Rs. " + coupon.getMinOrderAmount() + " required for " + coupon.getCode());
        }
        return coupon;
    }

    public BigDecimal calculateDiscount(Coupon coupon, BigDecimal subtotal) {
        BigDecimal discount;
        if (coupon.getDiscountType() == DiscountType.FIXED) {
            discount = coupon.getDiscountValue();
        } else {
            discount = subtotal.multiply(coupon.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            if (coupon.getMaxDiscountAmount() != null && discount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
                discount = coupon.getMaxDiscountAmount();
            }
        }
        return discount.min(subtotal);
    }

    @Transactional
    public void recordUsage(Coupon coupon, User user, Order order, BigDecimal discountApplied) {
        coupon.setUsageCount(coupon.getUsageCount() + 1);
        couponRepository.save(coupon);

        CouponUsage usage = new CouponUsage();
        usage.setCoupon(coupon);
        usage.setUser(user);
        usage.setOrder(order);
        usage.setDiscountApplied(discountApplied);
        couponUsageRepository.save(usage);
    }

    private CouponResponse toResponse(Coupon c) {
        return new CouponResponse(
                c.getId(),
                c.getCode(),
                c.getDescription(),
                c.getDiscountType(),
                c.getDiscountValue(),
                c.getMinOrderAmount(),
                c.getMaxDiscountAmount(),
                c.getValidFrom(),
                c.getValidUntil(),
                c.isActive()
        );
    }
}
