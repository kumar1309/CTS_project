package com.cts.promoengine.modules.campaign.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "campaign_segment")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CampaignSegment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long mappingId;

    @ManyToOne
    @JoinColumn(name = "campaign_id")
    private Campaign campaign;

    @ManyToOne
    @JoinColumn(name = "segment_id")
    private Segment segment;
}

