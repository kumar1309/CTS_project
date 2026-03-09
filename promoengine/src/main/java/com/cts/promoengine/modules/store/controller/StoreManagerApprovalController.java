package com.cts.promoengine.modules.store.controller;

import com.cts.promoengine.common.ApiResponse;
import com.cts.promoengine.modules.campaign.entity.Campaign;
import com.cts.promoengine.modules.campaign.repository.CampaignRepository;
import com.cts.promoengine.modules.coupon.entity.Coupon;
import com.cts.promoengine.modules.coupon.repository.CouponRepository;
import com.cts.promoengine.modules.promotion.entity.Promotion;
import com.cts.promoengine.modules.promotion.repository.PromotionRepository;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/store/approvals")
@RequiredArgsConstructor
public class StoreManagerApprovalController {

    private final PromotionRepository promotionRepository;
    private final CampaignRepository campaignRepository;
    private final CouponRepository couponRepository;

    @GetMapping("/promotions")
    @PreAuthorize("hasRole('STORE_MANAGER')")
    public ResponseEntity<ApiResponse<List<Promotion>>> pendingPromotions() {
        return ResponseEntity.ok(ApiResponse.ok("Pending promotions",
                promotionRepository.findByStatus("PENDING")));
    }

    @PostMapping("/promotions/{id}")
    @PreAuthorize("hasRole('STORE_MANAGER')")
    public ResponseEntity<ApiResponse<Promotion>> approvePromotion(
            @PathVariable Long id, @RequestParam @NotNull Boolean approve) {
        Promotion promotion = promotionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Promotion not found"));
        promotion.setStatus(Boolean.TRUE.equals(approve) ? "APPROVED" : "REJECTED");
        promotionRepository.save(promotion);
        return ResponseEntity.ok(ApiResponse.ok("Promotion updated", promotion));
    }

    @GetMapping("/campaigns")
    @PreAuthorize("hasRole('STORE_MANAGER')")
    public ResponseEntity<ApiResponse<List<Campaign>>> pendingCampaigns() {
        return ResponseEntity.ok(ApiResponse.ok("Pending campaigns", campaignRepository.findAll()));
    }

    @PostMapping("/campaigns/{id}")
    @PreAuthorize("hasRole('STORE_MANAGER')")
    public ResponseEntity<ApiResponse<Campaign>> approveCampaign(
            @PathVariable Long id, @RequestParam @NotNull Boolean approve) {
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Campaign not found"));
        campaign.setStatus(Boolean.TRUE.equals(approve) ? "APPROVED" : "REJECTED");
        campaignRepository.save(campaign);
        return ResponseEntity.ok(ApiResponse.ok("Campaign updated", campaign));
    }

    @GetMapping("/coupons")
    @PreAuthorize("hasRole('STORE_MANAGER')")
    public ResponseEntity<ApiResponse<List<Coupon>>> pendingCoupons() {
        return ResponseEntity.ok(ApiResponse.ok("Pending coupons", couponRepository.findAll()));
    }

    @PostMapping("/coupons/{id}")
    @PreAuthorize("hasRole('STORE_MANAGER')")
    public ResponseEntity<ApiResponse<Coupon>> approveCoupon(
            @PathVariable Long id, @RequestParam @NotNull Boolean approve) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Coupon not found"));
        coupon.setStatus(Boolean.TRUE.equals(approve) ? "APPROVED" : "REJECTED");
        couponRepository.save(coupon);
        return ResponseEntity.ok(ApiResponse.ok("Coupon updated", coupon));
    }
}

