package com.bookworm.coupon.controller;

import com.bookworm.coupon.dto.CouponDtos.CouponResponse;
import com.bookworm.coupon.dto.CouponDtos.CouponValidateRequest;
import com.bookworm.coupon.dto.CouponDtos.CouponValidationResponse;
import com.bookworm.coupon.dto.CouponDtos.CreateCouponRequest;
import com.bookworm.coupon.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/coupons")
@RequiredArgsConstructor
@Tag(name = "Coupons", description = "Coupon validation and administration")
public class CouponController {

    private final CouponService couponService;

    @GetMapping
    @Operation(summary = "List active promotional coupons")
    public List<CouponResponse> listActiveCoupons() {
        return couponService.listActiveCoupons();
    }

    @PostMapping("/validate")
    @Operation(summary = "Validate a coupon code against an order subtotal")
    public CouponValidationResponse validateCoupon(@Valid @RequestBody CouponValidateRequest request) {
        return couponService.validateCoupon(request.code(), request.orderSubtotal());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new coupon (Admin only)")
    public CouponResponse createCoupon(@Valid @RequestBody CreateCouponRequest request) {
        return couponService.createCoupon(request);
    }
}
