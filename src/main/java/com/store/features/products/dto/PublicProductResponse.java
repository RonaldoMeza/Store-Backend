package com.store.features.products.dto;

import com.store.features.products.entity.Product;

import java.math.BigDecimal;

public record PublicProductResponse(
        String name,
        String slug,
        String description,
        BigDecimal price,
        String currency,
        String imageUrl,
        Product.ProductType type) {
    public static PublicProductResponse from(Product product) {
        return new PublicProductResponse(
                product.getName(),
                product.getSlug(),
                product.getDescription(),
                product.getPrice(),
                product.getCurrency(),
                product.getImageUrl(),
                product.getType());
    }
}
