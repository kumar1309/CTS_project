package com.cts.promoengine.modules.promotion.repository;

import com.cts.promoengine.modules.promotion.entity.Rule;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RuleRepository extends JpaRepository<Rule, Long> {
}

