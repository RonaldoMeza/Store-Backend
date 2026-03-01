package com.store.features.products.controller;

import com.store.features.products.dto.CreateProductRequest;
import com.store.features.products.dto.UpdateProductRequest;
import com.store.features.products.dto.ProductDetailResponse;
import com.store.features.products.dto.ProductResponse;
import com.store.features.products.entity.Product;
import com.store.features.products.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public List<ProductResponse> list(@RequestParam(required = false) Product.ProductType type,
                                   @RequestParam(required = false) String category) {
        return productService.list(type, category);
    }

    @GetMapping("/{slug}")
    public ProductDetailResponse detail(@PathVariable String slug) {
        return productService.detail(slug);
    }

    @GetMapping("/admin/{slug}")
    public ProductDetailResponse adminDetail(@PathVariable String slug) {
        return productService.getAdminProductBySlug(slug);
    }

    @GetMapping("/search")
    public List<ProductResponse> search(@RequestParam String q,
                                     @RequestParam(required = false) String category) {
        return productService.search(q, category);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductDetailResponse create(@RequestBody CreateProductRequest request) {
        return productService.create(request);
    }

    // Actualiza un producto existente (incluye categorías y detalles de curso)
    @PutMapping("/{id}")
    public ProductDetailResponse update(@PathVariable UUID id, @RequestBody UpdateProductRequest request) {
        return productService.update(id, request);
    }
}
