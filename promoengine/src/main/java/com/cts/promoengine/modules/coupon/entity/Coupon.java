package com.cts.promoengine.modules.coupon.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "coupon")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long couponId;

    @Column(unique = true)
    private String code;

    private String description;

    private String discountType;

    private Double discountValue;

    private Integer usageLimit;

    private Double minPurchaseAmount;

    private Double maxDiscount;

    private LocalDate startDate;

    private LocalDate endDate;

    private String status;
}

