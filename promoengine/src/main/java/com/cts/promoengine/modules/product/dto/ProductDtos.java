package com.cts.promoengine.modules.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ProductDtos {

    public record CreateCategoryRequest(
            @NotBlank String name,
            Long parentCategoryId
    ) {}

    public record CreateProductRequest(
            @NotBlank String name,
            @NotBlank String sku,
            @NotNull Long categoryId,
            @NotNull Double price,
            String imageUrl
    ) {}
}

