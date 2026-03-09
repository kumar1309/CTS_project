package com.cts.promoengine.modules.campaign.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public class CampaignDtos {

    public record CreateCampaignRequest(
            @NotBlank String name,
            String description,
            @NotBlank String channel,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate,
            @NotNull Integer minAge,
            @NotNull Integer maxAge,
            List<Long> productIds,
            List<Long> categoryIds
    ) {}
}

