package com.cts.promoengine.modules.analytics.repository;

import com.cts.promoengine.modules.analytics.entity.PromoReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PromoReportRepository extends JpaRepository<PromoReport, Long> {
}

