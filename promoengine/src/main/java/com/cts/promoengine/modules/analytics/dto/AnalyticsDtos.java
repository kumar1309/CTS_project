package com.cts.promoengine.modules.analytics.dto;

import java.time.LocalDateTime;

public class AnalyticsDtos {

    public record DashboardSummary(
            long totalRedemptions,
            double totalRevenue,
            double averageDiscount
    ) {}

    public record TopPromotion(
            String promotionName,
            long redemptions,
            double totalDiscount
    ) {}

    public record RecentRedemption(
            String customerName,
            double originalAmount,
            double discount,
            double finalAmount,
            LocalDateTime date
    ) {}
}

