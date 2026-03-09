package com.cts.promoengine.modules.coupon.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class CouponDtos {

    public record CreateCouponRequest(
            @NotBlank String code,
            String description,
            @NotBlank String discountType,
            @NotNull Double discountValue,
            Integer usageLimit,
            Double minPurchaseAmount,
            Double maxDiscount,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate
    ) {}
}

