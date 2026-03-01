package com.store.features.categories.dto;

import java.util.UUID;

public record CreateCategoryRequest(
    String name,
    String description,
    UUID parentId
) {}
