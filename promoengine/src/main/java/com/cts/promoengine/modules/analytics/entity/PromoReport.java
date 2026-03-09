package com.cts.promoengine.modules.analytics.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "promo_report")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromoReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reportId;

    private String scope;

    @Lob
    private String metrics;

    private LocalDateTime generatedDate;
}

