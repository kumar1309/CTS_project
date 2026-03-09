package com.cts.promoengine.modules.coupon.repository;

import com.cts.promoengine.modules.coupon.entity.CouponRedemption;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CouponRedemptionRepository extends JpaRepository<CouponRedemption, Long> {
}

