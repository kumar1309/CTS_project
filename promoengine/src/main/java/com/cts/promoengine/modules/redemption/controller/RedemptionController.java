package com.cts.promoengine.modules.redemption.controller;

import com.cts.promoengine.common.ApiResponse;
import com.cts.promoengine.modules.identity.entity.User;
import com.cts.promoengine.modules.identity.repository.UserRepository;
import com.cts.promoengine.modules.redemption.dto.CheckoutDtos;
import com.cts.promoengine.modules.redemption.service.RedemptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/redemption")
@RequiredArgsConstructor
@Slf4j
public class RedemptionController {

    private final RedemptionService redemptionService;
    private final UserRepository userRepository;

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth != null ? auth.getName() : null;
        return email != null
                ? userRepository.findByEmail(email).orElse(null)
                : null;
    }

    @PostMapping("/checkout")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<CheckoutDtos.CheckoutSummary>> checkout(
            @Valid @RequestBody CheckoutDtos.CheckoutRequest request) {
        var summary = redemptionService.checkout(request);
        return ResponseEntity.ok(ApiResponse.ok("Checkout summary", summary));
    }

    public record CompleteRequest(
            String orderId,
            @Valid CheckoutDtos.CheckoutRequest checkout
    ) {}

    @PostMapping("/complete")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<CheckoutDtos.CheckoutSummary>> complete(
            @Valid @RequestBody CompleteRequest request) {
        User user = currentUser();
        if (user == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("User not found for completion"));
        }
        var summary = redemptionService.completeOrder(
                request.orderId() != null ? request.orderId() : "ORDER-" + System.currentTimeMillis(),
                request.checkout(),
                user);
        return ResponseEntity.ok(ApiResponse.ok("Order completed", summary));
    }
}

