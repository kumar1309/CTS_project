package com.cts.promoengine.modules.product.controller;

import com.cts.promoengine.common.ApiResponse;
import com.cts.promoengine.modules.product.dto.ProductDtos;
import com.cts.promoengine.modules.product.entity.Category;
import com.cts.promoengine.modules.product.entity.Product;
import com.cts.promoengine.modules.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/catalog")
@RequiredArgsConstructor
public class AdminCatalogController {

    private final ProductService productService;

    @PostMapping("/categories")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Category>> createCategory(
            @Valid @RequestBody ProductDtos.CreateCategoryRequest request) {
        Category category = productService.createCategory(request);
        return ResponseEntity.ok(ApiResponse.ok("Category created", category));
    }

    @PostMapping("/products")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Product>> createProduct(
            @Valid @RequestBody ProductDtos.CreateProductRequest request) {
        Product product = productService.createProduct(request);
        return ResponseEntity.ok(ApiResponse.ok("Product created", product));
    }

    @GetMapping("/products")
    @PreAuthorize("hasAnyRole('ADMIN','MERCHANDISER','MARKETING_MANAGER','STORE_MANAGER')")
    public ResponseEntity<ApiResponse<List<Product>>> listProducts() {
        return ResponseEntity.ok(ApiResponse.ok("Products fetched", productService.getAllProducts()));
    }
}

