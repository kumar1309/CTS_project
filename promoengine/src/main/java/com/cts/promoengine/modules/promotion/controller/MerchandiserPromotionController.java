package com.cts.promoengine.modules.promotion.controller;

import com.cts.promoengine.common.ApiResponse;
import com.cts.promoengine.modules.promotion.dto.PromotionDtos;
import com.cts.promoengine.modules.promotion.entity.Promotion;
import com.cts.promoengine.modules.promotion.service.PromotionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/merchandising/promotions")
@RequiredArgsConstructor
public class MerchandiserPromotionController {

    private final PromotionService promotionService;

    @PostMapping
    @PreAuthorize("hasRole('MERCHANDISER')")
    public ResponseEntity<ApiResponse<Promotion>> createPromotion(
            @Valid @RequestBody PromotionDtos.CreatePromotionRequest request) {
        Promotion promotion = promotionService.createPromotion(request);
        return ResponseEntity.ok(ApiResponse.ok("Promotion created and sent for approval", promotion));
    }

    @GetMapping
    @PreAuthorize("hasRole('MERCHANDISER')")
    public ResponseEntity<ApiResponse<List<Promotion>>> myPromotions() {
        // In a full version we would filter by creator; for now just return all.
        return ResponseEntity.ok(ApiResponse.ok("Promotions fetched", promotionService.pendingPromotions()));
    }
}

