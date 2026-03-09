package com.cts.promoengine.modules.redemption.entity;

import com.cts.promoengine.modules.identity.entity.User;
import com.cts.promoengine.modules.promotion.entity.Promotion;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "redemption")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Redemption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long redemptionId;

    @ManyToOne
    @JoinColumn(name = "promotion_id")
    private Promotion promotion;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private String orderId;

    /**
     * Total discount applied on this order (promotions + coupons).
     */
    private Double redeemedValue;

    private Double originalAmount;

    private Double finalAmount;

    private LocalDateTime redemptionDate;
}

