package com.store.features.categories.controller;

import com.store.features.categories.dto.AdminCategoryResponse;
import com.store.features.categories.dto.AdminCreateCategoryRequest;
import com.store.features.categories.dto.AdminUpdateCategoryRequest;
import com.store.features.categories.entity.Category;
import com.store.features.categories.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.text.Normalizer;
import java.util.List;
import java.util.UUID;
import java.util.Locale;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminCategoryController {

    private final CategoryRepository categoryRepository;
    private static final Pattern NONLATIN = Pattern.compile("[^\\w-]");
    private static final Pattern WHITESPACE = Pattern.compile("[\\s]");

    @GetMapping
    public List<AdminCategoryResponse> list() {
        return categoryRepository.findAll(Sort.by("name")).stream()
                .map(AdminCategoryResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public AdminCategoryResponse getById(@PathVariable UUID id) {
        return categoryRepository.findById(id)
                .map(AdminCategoryResponse::from)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminCategoryResponse create(@RequestBody AdminCreateCategoryRequest request) {
        Category parent = null;
        if (request.parentId() != null) {
            parent = categoryRepository.findById(request.parentId())
                    .orElseThrow(() -> new IllegalArgumentException("Parent category not found"));
        }

        String slug = toSlug(request.name());
        if (categoryRepository.findBySlug(slug).isPresent()) {
            slug = slug + "-" + System.currentTimeMillis();
        }

        Category category = Category.builder()
                .name(request.name())
                .description(request.description())
                .slug(slug)
                .parent(parent)
                .build();

        return AdminCategoryResponse.from(categoryRepository.save(category));
    }

    @PutMapping("/{id}")
    public AdminCategoryResponse update(@PathVariable UUID id, @RequestBody AdminUpdateCategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        if (request.name() != null) category.setName(request.name());
        if (request.description() != null) category.setDescription(request.description());
        if (request.parentId() != null) {
            Category parent = categoryRepository.findById(request.parentId())
                    .orElseThrow(() -> new IllegalArgumentException("Parent category not found"));
            category.setParent(parent);
        }
        return AdminCategoryResponse.from(categoryRepository.save(category));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        categoryRepository.deleteById(id);
    }

    private String toSlug(String input) {
        String nowhitespace = WHITESPACE.matcher(input).replaceAll("-");
        String normalized = Normalizer.normalize(nowhitespace, Normalizer.Form.NFD);
        String slug = NONLATIN.matcher(normalized).replaceAll("");
        return slug.toLowerCase(Locale.ENGLISH);
    }
}
