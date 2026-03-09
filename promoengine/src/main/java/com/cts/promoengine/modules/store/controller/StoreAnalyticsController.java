package com.cts.promoengine.modules.store.controller;

import com.cts.promoengine.common.ApiResponse;
import com.cts.promoengine.modules.analytics.dto.AnalyticsDtos;
import com.cts.promoengine.modules.analytics.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/store/analytics")
@RequiredArgsConstructor
public class StoreAnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/summary")
    @PreAuthorize("hasRole('STORE_MANAGER')")
    public ResponseEntity<ApiResponse<AnalyticsDtos.DashboardSummary>> summary() {
        return ResponseEntity.ok(ApiResponse.ok("Summary", analyticsService.summary()));
    }

    @GetMapping("/top-promotions")
    @PreAuthorize("hasRole('STORE_MANAGER')")
    public ResponseEntity<ApiResponse<List<AnalyticsDtos.TopPromotion>>> topPromotions() {
        return ResponseEntity.ok(ApiResponse.ok("Top promotions", analyticsService.topPromotions()));
    }

    @GetMapping("/recent-redemptions")
    @PreAuthorize("hasRole('STORE_MANAGER')")
    public ResponseEntity<ApiResponse<List<AnalyticsDtos.RecentRedemption>>> recentRedemptions() {
        return ResponseEntity.ok(ApiResponse.ok("Recent redemptions", analyticsService.recentRedemptions()));
    }
}

