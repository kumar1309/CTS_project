package com.cts.promoengine.modules.analytics.service;

import com.cts.promoengine.modules.analytics.dto.AnalyticsDtos;
import com.cts.promoengine.modules.redemption.entity.Redemption;
import com.cts.promoengine.modules.redemption.repository.RedemptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final RedemptionRepository redemptionRepository;

    public AnalyticsDtos.DashboardSummary summary() {
        List<Redemption> all = redemptionRepository.findAll();
        long totalRedemptions = all.size();
        double totalRevenue = all.stream()
                .mapToDouble(r -> r.getFinalAmount() != null ? r.getFinalAmount() : 0.0)
                .sum();
        double totalDiscount = all.stream()
                .mapToDouble(r -> r.getRedeemedValue() != null ? r.getRedeemedValue() : 0.0)
                .sum();
        double averageDiscount = totalRedemptions == 0 ? 0.0 : totalDiscount / totalRedemptions;

        return new AnalyticsDtos.DashboardSummary(totalRedemptions, totalRevenue, averageDiscount);
    }

    public List<AnalyticsDtos.TopPromotion> topPromotions() {
        List<Redemption> all = redemptionRepository.findAll();
        Map<String, List<Redemption>> byPromo = all.stream()
                .filter(r -> r.getPromotion() != null)
                .collect(Collectors.groupingBy(r -> r.getPromotion().getName()));

        return byPromo.entrySet().stream()
                .map(e -> {
                    long count = e.getValue().size();
                    double totalDiscount = e.getValue().stream()
                            .mapToDouble(r -> r.getRedeemedValue() != null ? r.getRedeemedValue() : 0.0)
                            .sum();
                    return new AnalyticsDtos.TopPromotion(e.getKey(), count, totalDiscount);
                })
                .sorted(Comparator.comparingLong(AnalyticsDtos.TopPromotion::redemptions).reversed())
                .limit(5)
                .toList();
    }

    public List<AnalyticsDtos.RecentRedemption> recentRedemptions() {
        return redemptionRepository.findAll().stream()
                .sorted(Comparator.comparing(Redemption::getRedemptionDate).reversed())
                .limit(10)
                .map(r -> new AnalyticsDtos.RecentRedemption(
                        r.getUser() != null ? r.getUser().getName() : "Customer",
                        r.getOriginalAmount() != null ? r.getOriginalAmount() : 0.0,
                        r.getRedeemedValue() != null ? r.getRedeemedValue() : 0.0,
                        r.getFinalAmount() != null ? r.getFinalAmount() : 0.0,
                        r.getRedemptionDate()
                ))
                .toList();
    }
}

