package com.cts.promoengine.modules.redemption.service;

import com.cts.promoengine.common.exception.BusinessException;
import com.cts.promoengine.modules.coupon.entity.Coupon;
import com.cts.promoengine.modules.coupon.entity.CouponRedemption;
import com.cts.promoengine.modules.coupon.repository.CouponRedemptionRepository;
import com.cts.promoengine.modules.coupon.repository.CouponRepository;
import com.cts.promoengine.modules.identity.entity.User;
import com.cts.promoengine.modules.product.entity.Product;
import com.cts.promoengine.modules.product.entity.ProductEligibility;
import com.cts.promoengine.modules.product.repository.ProductEligibilityRepository;
import com.cts.promoengine.modules.product.repository.ProductRepository;
import com.cts.promoengine.modules.promotion.entity.Promotion;
import com.cts.promoengine.modules.promotion.repository.PromotionRepository;
import com.cts.promoengine.modules.redemption.dto.CheckoutDtos;
import com.cts.promoengine.modules.redemption.entity.Redemption;
import com.cts.promoengine.modules.redemption.repository.RedemptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedemptionService {

    private final ProductRepository productRepository;
    private final ProductEligibilityRepository productEligibilityRepository;
    private final CouponRepository couponRepository;
    private final RedemptionRepository redemptionRepository;
    private final CouponRedemptionRepository couponRedemptionRepository;
    private final PromotionRepository promotionRepository;

    public CheckoutDtos.CheckoutSummary checkout(CheckoutDtos.CheckoutRequest request) {
        Map<Long, Integer> qtyByProductId = request.items().stream()
                .collect(Collectors.toMap(
                        CheckoutDtos.CartItem::productId,
                        CheckoutDtos.CartItem::quantity));

        List<Product> products = productRepository.findAllById(qtyByProductId.keySet());
        if (products.isEmpty()) {
            throw new BusinessException("No valid products in cart");
        }

        double subtotal = products.stream()
                .mapToDouble(p -> p.getPrice() * qtyByProductId.getOrDefault(p.getProductId(), 0))
                .sum();

        LocalDate today = LocalDate.now();

        // Promotion discounts
        List<ProductEligibility> eligibilities = productEligibilityRepository.findByProductIn(products);
        Map<Long, String> promoNames = new HashMap<>();
        double promotionDiscount = 0.0;

        for (ProductEligibility pe : eligibilities) {
            var promo = pe.getPromotion();
            if (!"APPROVED".equalsIgnoreCase(promo.getStatus())) {
                continue;
            }
            if (promo.getStartDate() != null && today.isBefore(promo.getStartDate())) {
                continue;
            }
            if (promo.getEndDate() != null && today.isAfter(promo.getEndDate())) {
                continue;
            }
            Product product = pe.getProduct();
            int qty = qtyByProductId.getOrDefault(product.getProductId(), 0);
            if (qty == 0) {
                continue;
            }
            double lineTotal = product.getPrice() * qty;

            if (promo.getMinQuantity() != null && qty < promo.getMinQuantity()) {
                continue;
            }
            if (promo.getMinAmount() != null && subtotal < promo.getMinAmount()) {
                continue;
            }

            double discountForLine = 0.0;
            if ("PERCENT".equalsIgnoreCase(promo.getDiscountType())) {
                discountForLine = lineTotal * (promo.getDiscountValue() / 100.0);
            } else if ("FLAT".equalsIgnoreCase(promo.getDiscountType())) {
                discountForLine = Math.min(promo.getDiscountValue(), lineTotal);
            }
            if (discountForLine > 0) {
                promotionDiscount += discountForLine;
                promoNames.putIfAbsent(promo.getPromotionId(), promo.getName());
            }
        }

        // Coupon discount
        double couponDiscount = 0.0;
        String appliedCoupon = null;
        if (request.couponCode() != null && !request.couponCode().isBlank()) {
            Optional<Coupon> optCoupon = couponRepository.findByCode(request.couponCode());
            if (optCoupon.isPresent()) {
                Coupon coupon = optCoupon.get();
                if ("APPROVED".equalsIgnoreCase(coupon.getStatus())
                        && (coupon.getStartDate() == null || !today.isBefore(coupon.getStartDate()))
                        && (coupon.getEndDate() == null || !today.isAfter(coupon.getEndDate()))) {

                    double base = Math.max(0.0, subtotal - promotionDiscount);
                    if (coupon.getMinPurchaseAmount() != null && base < coupon.getMinPurchaseAmount()) {
                        log.info("Coupon {} not applied, min purchase not met", coupon.getCode());
                    } else {
                        if ("PERCENT".equalsIgnoreCase(coupon.getDiscountType())) {
                            couponDiscount = base * (coupon.getDiscountValue() / 100.0);
                        } else if ("FLAT".equalsIgnoreCase(coupon.getDiscountType())) {
                            couponDiscount = Math.min(coupon.getDiscountValue(), base);
                        }
                        if (coupon.getMaxDiscount() != null) {
                            couponDiscount = Math.min(couponDiscount, coupon.getMaxDiscount());
                        }
                        appliedCoupon = coupon.getCode();
                    }
                }
            }
        }

        double total = Math.max(0.0, subtotal - promotionDiscount - couponDiscount);

        return new CheckoutDtos.CheckoutSummary(
                subtotal,
                promotionDiscount,
                couponDiscount,
                total,
                new ArrayList<>(promoNames.values()),
                appliedCoupon
        );
    }

    public CheckoutDtos.CheckoutSummary completeOrder(String orderId,
                                                      CheckoutDtos.CheckoutRequest request,
                                                      User user) {
        CheckoutDtos.CheckoutSummary summary = checkout(request);

        // Persist aggregated redemption record (promotion is optional if many applied)
        if (summary.promotionDiscount() > 0) {
            Promotion promo = null;
            if (!summary.appliedPromotions().isEmpty()) {
                String firstName = summary.appliedPromotions().get(0);
                promo = promotionRepository.findByName(firstName).stream().findFirst().orElse(null);
            }
            Redemption redemption = Redemption.builder()
                    .promotion(promo)
                    .user(user)
                    .orderId(orderId)
                    .redeemedValue(summary.promotionDiscount())
                    .originalAmount(summary.subtotal())
                    .finalAmount(summary.total())
                    .redemptionDate(LocalDateTime.now())
                    .build();
            redemptionRepository.save(redemption);
        }

        if (summary.appliedCoupon() != null) {
            couponRepository.findByCode(summary.appliedCoupon()).ifPresent(coupon -> {
                CouponRedemption cr = CouponRedemption.builder()
                        .coupon(coupon)
                        .user(user)
                        .orderId(orderId)
                        .redemptionDate(LocalDateTime.now())
                        .build();
                couponRedemptionRepository.save(cr);
            });
        }

        log.info("Order {} completed for user {} with total {}", orderId, user.getEmail(), summary.total());
        return summary;
    }
}

