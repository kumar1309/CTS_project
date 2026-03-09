package com.cts.promoengine.modules.identity.repository;

import com.cts.promoengine.modules.identity.entity.CustomerProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerProfileRepository extends JpaRepository<CustomerProfile, Long> {
}

