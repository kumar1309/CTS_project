package com.cts.promoengine.modules.promotion.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "rule")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Rule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long ruleId;

    @ManyToOne
    @JoinColumn(name = "promotion_id")
    private Promotion promotion;

    @Lob
    private String expression;

    private Integer priority;

    private String status;
}

