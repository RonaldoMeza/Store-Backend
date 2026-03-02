package com.store.features.products.controller;

import com.store.features.products.dto.AdminProductDetailResponse;
import com.store.features.products.dto.AdminProductResponse;
import com.store.features.products.dto.AdminCreateProductRequest;
import com.store.features.products.dto.AdminUpdateProductRequest;
import com.store.features.products.entity.Product;
import com.store.features.products.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminProductController {

    private final ProductService productService;

    @GetMapping
    public List<AdminProductResponse> list(@RequestParam(required = false) Product.ProductType type,
                                           @RequestParam(required = false) String category) {
        return productService.listAdmin(type, category);
    }

    @GetMapping("/{id}")
    public AdminProductDetailResponse getById(@PathVariable UUID id) {
        return productService.getAdminProductById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminProductDetailResponse create(@RequestBody AdminCreateProductRequest request) {
        return productService.create(request);
    }

    @PutMapping("/{id}")
    public AdminProductDetailResponse update(@PathVariable UUID id, @RequestBody AdminUpdateProductRequest request) {
        return productService.update(id, request);
    }
}
