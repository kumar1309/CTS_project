package com.cts.promoengine.modules.campaign.repository;

import com.cts.promoengine.modules.campaign.entity.Campaign;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampaignRepository extends JpaRepository<Campaign, Long> {
}

