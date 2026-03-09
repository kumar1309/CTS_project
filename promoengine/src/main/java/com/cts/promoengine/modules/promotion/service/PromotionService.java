package com.cts.promoengine.modules.promotion.service;

import com.cts.promoengine.modules.identity.entity.User;
import com.cts.promoengine.modules.identity.repository.UserRepository;
import com.cts.promoengine.modules.notification.service.NotificationService;
import com.cts.promoengine.modules.product.entity.Product;
import com.cts.promoengine.modules.product.entity.ProductEligibility;
import com.cts.promoengine.modules.product.repository.ProductEligibilityRepository;
import com.cts.promoengine.modules.product.repository.ProductRepository;
import com.cts.promoengine.modules.promotion.dto.PromotionDtos;
import com.cts.promoengine.modules.promotion.entity.Promotion;
import com.cts.promoengine.modules.promotion.repository.PromotionRepository;
import com.cts.promoengine.security.Role;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PromotionService {

    private final PromotionRepository promotionRepository;
    private final ProductRepository productRepository;
    private final ProductEligibilityRepository productEligibilityRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public Promotion createPromotion(PromotionDtos.CreatePromotionRequest request) {
        Promotion promotion = Promotion.builder()
                .name(request.name())
                .description(request.description())
                .discountType(request.discountType())
                .discountValue(request.discountValue())
                .minQuantity(request.minQuantity())
                .minAmount(request.minAmount())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .status("PENDING")
                .build();

        Promotion saved = promotionRepository.save(promotion);

        // Create eligibility mappings for selected products and categories.
        List<Product> products = productRepository.findAllById(request.productIds());
        products.forEach(product -> {
            ProductEligibility eligibility = ProductEligibility.builder()
                    .product(product)
                    .promotion(saved)
                    .build();
            productEligibilityRepository.save(eligibility);
        });

        if (request.categoryIds() != null && !request.categoryIds().isEmpty()) {
            List<Product> categoryProducts =
                    productRepository.findByCategory_CategoryIdIn(request.categoryIds());
            categoryProducts.forEach(product -> {
                ProductEligibility eligibility = ProductEligibility.builder()
                        .product(product)
                        .promotion(saved)
                        .build();
                productEligibilityRepository.save(eligibility);
            });
        }

        log.info("Promotion {} created for {} directly selected products", saved.getName(), products.size());

        // Notify store managers for approval
        List<User> storeManagers = userRepository.findByRole(Role.STORE_MANAGER);
        for (User sm : storeManagers) {
            notificationService.notify(sm, "Promotion",
                    "New promotion \"" + saved.getName() + "\" requires approval");
        }
        return saved;
    }

    public List<Promotion> pendingPromotions() {
        return promotionRepository.findByStatus("PENDING");
    }

    public Promotion approve(Long promotionId, boolean approve) {
        Promotion promotion = promotionRepository.findById(promotionId)
                .orElseThrow(() -> new IllegalArgumentException("Promotion not found"));
        promotion.setStatus(approve ? "APPROVED" : "REJECTED");
        Promotion saved = promotionRepository.save(promotion);
        log.info("Promotion {} status changed to {}", saved.getName(), saved.getStatus());
        return saved;
    }
}

