package com.store.features.products.controller;

import com.store.features.products.dto.PublicProductDetailResponse;
import com.store.features.products.dto.PublicProductResponse;
import com.store.features.products.entity.Product;
import com.store.features.products.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class PublicProductController {

    private final ProductService productService;

    @GetMapping
    public List<PublicProductResponse> list(@RequestParam(required = false) Product.ProductType type,
            @RequestParam(required = false) String category) {
        return productService.listPublic(type, category);
    }

    @GetMapping("/{slug}")
    public PublicProductDetailResponse detail(@PathVariable String slug) {
        return productService.detailPublic(slug);
    }

    @GetMapping("/search")
    public List<PublicProductResponse> search(@RequestParam String q,
            @RequestParam(required = false) String category) {
        return productService.searchPublic(q, category);
    }
}
