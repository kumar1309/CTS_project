package com.cts.promoengine.modules.catalog.controller;

import com.cts.promoengine.common.ApiResponse;
import com.cts.promoengine.modules.product.entity.Product;
import com.cts.promoengine.modules.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/catalog")
@RequiredArgsConstructor
public class CustomerCatalogController {

    private final ProductService productService;

    @GetMapping("/products")
    public ResponseEntity<ApiResponse<List<Product>>> listProducts() {
        return ResponseEntity.ok(ApiResponse.ok("Products for customers", productService.getAllProducts()));
    }
}

