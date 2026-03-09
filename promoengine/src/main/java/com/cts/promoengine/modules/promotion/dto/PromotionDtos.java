package com.cts.promoengine.modules.promotion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public class PromotionDtos {

    public record CreatePromotionRequest(
            @NotBlank String name,
            String description,
            @NotBlank String discountType,
            @NotNull Double discountValue,
            Integer minQuantity,
            Double minAmount,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate,
            List<Long> productIds,
            List<Long> categoryIds
    ) {}
}

