package com.store.features.products.dto;

import com.store.features.products.entity.Product;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        String slug,
        String description,
        BigDecimal price,
        String currency,
        String imageUrl,
        Product.ProductType type,
        Product.ProductStatus status,
        Integer stock,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getSlug(),
                product.getDescription(),
                product.getPrice(),
                product.getCurrency(),
                product.getImageUrl(),
                product.getType(),
                product.getStatus(),
                product.getStock(),
                product.getCreatedAt(),
                product.getUpdatedAt());
    }
}
