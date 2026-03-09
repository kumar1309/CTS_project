package com.cts.promoengine.modules.product.repository;

import com.cts.promoengine.modules.product.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}

