package com.store.features.categories.dto;

import com.store.features.categories.entity.Category;

public record PublicCategoryResponse(
        String name,
        String slug,
        String description
) {
    public static PublicCategoryResponse from(Category category) {
        return new PublicCategoryResponse(
                category.getName(),
                category.getSlug(),
                category.getDescription()
        );
    }
}
