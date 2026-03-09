package com.cts.promoengine.modules.promotion.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "promotion")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Promotion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long promotionId;

    private String name;

    @Column(length = 1000)
    private String description;

    private String discountType; // Flat/Percent/BOGO/MixMatch

    private Double discountValue;

    private Integer minQuantity;

    private Double minAmount;

    private LocalDate startDate;

    private LocalDate endDate;

    private String status; // PENDING/APPROVED/REJECTED
}

