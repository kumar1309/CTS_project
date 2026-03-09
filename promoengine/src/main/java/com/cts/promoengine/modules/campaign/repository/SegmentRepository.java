package com.cts.promoengine.modules.campaign.repository;

import com.cts.promoengine.modules.campaign.entity.Segment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SegmentRepository extends JpaRepository<Segment, Long> {
}

