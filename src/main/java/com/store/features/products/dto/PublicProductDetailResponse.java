package com.store.features.products.dto;

import com.store.features.categories.entity.Category;
import com.store.features.products.entity.Product;

import java.math.BigDecimal;
import java.util.List;

public record PublicProductDetailResponse(
        String name,
        String slug,
        String description,
        BigDecimal price,
        String currency,
        String imageUrl,
        Product.ProductType type,
        List<CategorySummary> categories,
        CourseDetailsResponse courseDetails) {
    public static PublicProductDetailResponse from(Product product) {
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
        return new PublicProductDetailResponse(
                product.getName(),
                product.getSlug(),
                product.getDescription(),
                product.getPrice(),
                product.getCurrency(),
                product.getImageUrl(),
                product.getType(),
                categories,
                courseDetails);
    }

    public record CategorySummary(
            String name,
            String slug) {
        public static CategorySummary from(Category category) {
            return new CategorySummary(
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
