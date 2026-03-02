package com.store.features.products.dto;

import com.store.features.courses.dto.CourseDetailsRequest;
import com.store.features.products.entity.Product;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

public record AdminUpdateProductRequest(
        String name,
        String slug,
        String description,
        BigDecimal price,
        String currency,
        Integer stock,
        String imageUrl,
        Product.ProductType type,
        Product.ProductStatus status,
        Set<UUID> categoryIds,
        CourseDetailsRequest courseDetails
) {}
