package com.cts.promoengine.modules.redemption.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class CheckoutDtos {

    public record CartItem(
            @NotNull Long productId,
            @NotNull Integer quantity
    ) {}

    public record CheckoutRequest(
            @NotEmpty List<CartItem> items,
            String couponCode
    ) {}

    public record CheckoutSummary(
            double subtotal,
            double promotionDiscount,
            double couponDiscount,
            double total,
            List<String> appliedPromotions,
            String appliedCoupon
    ) {}
}

