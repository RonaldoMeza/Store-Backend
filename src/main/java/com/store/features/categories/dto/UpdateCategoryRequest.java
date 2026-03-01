package com.store.features.categories.dto;

import java.util.UUID;

public record UpdateCategoryRequest(
        String name,
        String description,
        UUID parentId
) {}
