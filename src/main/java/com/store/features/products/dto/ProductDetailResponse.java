package com.store.features.products.dto;

import com.store.features.categories.entity.Category;
import com.store.features.products.entity.Product;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ProductDetailResponse(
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
                LocalDateTime updatedAt,
                List<CategorySummary> categories,
                CourseDetailsResponse courseDetails) {
        public static ProductDetailResponse from(Product product) {
                List<CategorySummary> categories = product.getCategories().stream()
                                .map(CategorySummary::from)
                                .toList();
                CourseDetailsResponse courseDetails = null;
                if (product.getType() == Product.ProductType.COURSE && product.getCourseDetails() != null) {
                        var cd = product.getCourseDetails();
                        courseDetails = new CourseDetailsResponse(
                                        cd.getLevel() != null ? cd.getLevel().name() : null,
                                        cd.getLanguageCode(),
                                        cd.getTotalLessons(),
                                        cd.getTotalDurationMinutes(),
                                        cd.getRequirements(),
                                        cd.getWhatYouWillLearn(),
                                        cd.getTargetAudience(),
                                        cd.getPreviewVideoAssetId()
                        );
                }
                return new ProductDetailResponse(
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
                                product.getUpdatedAt(),
                                categories,
                                courseDetails);
        }

        public record CategorySummary(
                        UUID id,
                        String name,
                        String slug) {
                public static CategorySummary from(Category category) {
                        return new CategorySummary(
                                        category.getId(),
                                        category.getName(),
                                        category.getSlug());
                }
        }

        public record CourseDetailsResponse(
                        String level,
                        String languageCode,
                        Integer totalLessons,
                        Integer totalDurationMinutes,
                        String requirements,
                        String whatYouWillLearn,
                        String targetAudience,
                        String previewVideoAssetId) {
        }
}
