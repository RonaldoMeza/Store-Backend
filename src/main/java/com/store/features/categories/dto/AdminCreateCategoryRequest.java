package com.store.features.categories.dto;

import java.util.UUID;

public record AdminCreateCategoryRequest(
    String name,
    String description,
    UUID parentId
) {}
