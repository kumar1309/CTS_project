package com.cts.promoengine.modules.coupon.service;

import com.cts.promoengine.modules.coupon.dto.CouponDtos;
import com.cts.promoengine.modules.coupon.entity.Coupon;
import com.cts.promoengine.modules.coupon.repository.CouponRepository;
import com.cts.promoengine.modules.identity.entity.User;
import com.cts.promoengine.modules.identity.repository.UserRepository;
import com.cts.promoengine.modules.notification.service.NotificationService;
import com.cts.promoengine.security.Role;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CouponService {

    private final CouponRepository couponRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public Coupon createCoupon(CouponDtos.CreateCouponRequest request) {
        Coupon coupon = Coupon.builder()
                .code(request.code())
                .description(request.description())
                .discountType(request.discountType())
                .discountValue(request.discountValue())
                .usageLimit(request.usageLimit())
                .minPurchaseAmount(request.minPurchaseAmount())
                .maxDiscount(request.maxDiscount())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .status("PENDING")
                .build();
        Coupon saved = couponRepository.save(coupon);

        List<User> storeManagers = userRepository.findByRole(Role.STORE_MANAGER);
        for (User sm : storeManagers) {
            notificationService.notify(sm, "Coupon",
                    "New coupon \"" + saved.getCode() + "\" requires approval");
        }
        log.info("Coupon {} created", saved.getCode());
        return saved;
    }
}

