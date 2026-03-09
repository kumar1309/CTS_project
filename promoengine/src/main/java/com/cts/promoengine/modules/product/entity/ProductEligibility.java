package com.cts.promoengine.modules.product.entity;

import com.cts.promoengine.modules.promotion.entity.Promotion;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "product_eligibility")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductEligibility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long eligibilityId;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne
    @JoinColumn(name = "promotion_id")
    private Promotion promotion;
}

