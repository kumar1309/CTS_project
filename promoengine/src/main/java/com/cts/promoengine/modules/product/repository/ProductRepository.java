package com.cts.promoengine.modules.product.repository;

import com.cts.promoengine.modules.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategory_CategoryIdIn(List<Long> categoryIds);
}

