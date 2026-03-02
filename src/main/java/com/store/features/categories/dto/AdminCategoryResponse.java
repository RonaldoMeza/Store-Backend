package com.store.features.categories.dto;

import com.store.features.categories.entity.Category;

import java.time.LocalDateTime;
import java.util.UUID;

public record AdminCategoryResponse(
        UUID id,
        String name,
        String slug,
        String description,
        UUID parentId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static AdminCategoryResponse from(Category category) {
        return new AdminCategoryResponse(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.getParent() == null ? null : category.getParent().getId(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}
