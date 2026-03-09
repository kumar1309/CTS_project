package com.cts.promoengine.modules.campaign.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "segment")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Segment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long segmentId;

    private String name;

    @Lob
    private String criteriaJson;
}

