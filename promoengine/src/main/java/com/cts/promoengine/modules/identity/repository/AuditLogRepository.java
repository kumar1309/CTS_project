package com.cts.promoengine.modules.identity.repository;

import com.cts.promoengine.modules.identity.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}

