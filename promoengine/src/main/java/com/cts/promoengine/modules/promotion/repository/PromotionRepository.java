package com.cts.promoengine.modules.promotion.repository;

import com.cts.promoengine.modules.promotion.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    List<Promotion> findByStatus(String status);

    List<Promotion> findByName(String name);
}

