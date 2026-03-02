package com.store.features.categories.controller;

import com.store.features.categories.dto.PublicCategoryResponse;
import com.store.features.categories.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class PublicCategoryController {

    private final CategoryRepository categoryRepository;

    @GetMapping
    public List<PublicCategoryResponse> list() {
        return categoryRepository.findAll(Sort.by("name")).stream()
                .map(PublicCategoryResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public PublicCategoryResponse getById(@PathVariable UUID id) {
        return categoryRepository.findById(id)
                .map(PublicCategoryResponse::from)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
    }
}
