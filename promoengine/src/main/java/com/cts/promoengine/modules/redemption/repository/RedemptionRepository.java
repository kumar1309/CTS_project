package com.cts.promoengine.modules.redemption.repository;

import com.cts.promoengine.modules.redemption.entity.Redemption;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RedemptionRepository extends JpaRepository<Redemption, Long> {
}

