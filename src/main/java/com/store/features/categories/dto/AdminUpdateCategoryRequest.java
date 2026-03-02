package com.store.features.categories.dto;

import java.util.UUID;

public record AdminUpdateCategoryRequest(
        String name,
        String description,
        UUID parentId
) {}
