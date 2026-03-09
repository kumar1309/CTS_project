package com.cts.promoengine.modules.product.repository;

import com.cts.promoengine.modules.product.entity.Product;
import com.cts.promoengine.modules.product.entity.ProductEligibility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductEligibilityRepository extends JpaRepository<ProductEligibility, Long> {

    List<ProductEligibility> findByProductIn(List<Product> products);
}

