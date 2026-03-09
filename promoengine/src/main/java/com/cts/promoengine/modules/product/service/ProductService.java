package com.cts.promoengine.modules.product.service;

import com.cts.promoengine.common.exception.BusinessException;
import com.cts.promoengine.modules.product.dto.ProductDtos;
import com.cts.promoengine.modules.product.entity.Category;
import com.cts.promoengine.modules.product.entity.Product;
import com.cts.promoengine.modules.product.repository.CategoryRepository;
import com.cts.promoengine.modules.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public Category createCategory(ProductDtos.CreateCategoryRequest request) {
        Category category = Category.builder()
                .name(request.name())
                .parentCategoryId(request.parentCategoryId())
                .build();
        Category saved = categoryRepository.save(category);
        log.info("Category created: {}", saved.getName());
        return saved;
    }

    public Product createProduct(ProductDtos.CreateProductRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new BusinessException("Category not found"));
        Product product = Product.builder()
                .name(request.name())
                .sku(request.sku())
                .category(category)
                .price(request.price())
                .status("ACTIVE")
                .imageUrl(request.imageUrl())
                .build();
        Product saved = productRepository.save(product);
        log.info("Product created: {}", saved.getName());
        return saved;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
}

