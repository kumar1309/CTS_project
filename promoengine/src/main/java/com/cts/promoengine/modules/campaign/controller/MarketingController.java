package com.cts.promoengine.modules.campaign.controller;

import com.cts.promoengine.common.ApiResponse;
import com.cts.promoengine.modules.campaign.dto.CampaignDtos;
import com.cts.promoengine.modules.campaign.entity.Campaign;
import com.cts.promoengine.modules.campaign.service.CampaignService;
import com.cts.promoengine.modules.coupon.dto.CouponDtos;
import com.cts.promoengine.modules.coupon.entity.Coupon;
import com.cts.promoengine.modules.coupon.service.CouponService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/marketing")
@RequiredArgsConstructor
public class MarketingController {

    private final CampaignService campaignService;
    private final CouponService couponService;

    @PostMapping("/campaigns")
    @PreAuthorize("hasRole('MARKETING_MANAGER')")
    public ResponseEntity<ApiResponse<Campaign>> createCampaign(
            @Valid @RequestBody CampaignDtos.CreateCampaignRequest request) {
        Campaign campaign = campaignService.createCampaign(request);
        return ResponseEntity.ok(ApiResponse.ok("Campaign created and sent for approval", campaign));
    }

    @PostMapping("/coupons")
    @PreAuthorize("hasRole('MARKETING_MANAGER')")
    public ResponseEntity<ApiResponse<Coupon>> createCoupon(
            @Valid @RequestBody CouponDtos.CreateCouponRequest request) {
        Coupon coupon = couponService.createCoupon(request);
        return ResponseEntity.ok(ApiResponse.ok("Coupon created and sent for approval", coupon));
    }
}

