package com.store.features.products.service;

import com.store.features.categories.entity.Category;
import com.store.features.categories.repository.CategoryRepository;
import com.store.features.products.dto.CreateProductRequest;
import com.store.features.products.dto.UpdateProductRequest;
import com.store.features.products.dto.ProductDetailResponse;
import com.store.features.products.dto.ProductResponse;
import com.store.features.products.entity.Product;
import com.store.features.products.repository.ProductRepository;
import com.store.features.courses.entity.CourseDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.text.Normalizer;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.UUID;

import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private static final Pattern NONLATIN = Pattern.compile("[^\\w-]");
    private static final Pattern WHITESPACE = Pattern.compile("[\\s]");

    public List<ProductResponse> list(Product.ProductType type, String categorySlug) {
        List<Product> products;
        if (categorySlug == null || categorySlug.isBlank()) {
            products = type == null
                    ? productRepository.findAll()
                    : productRepository.findByType(type);
        } else {
            products = type == null
                    ? productRepository.findByCategorySlug(categorySlug)
                    : productRepository.findByTypeAndCategorySlug(type, categorySlug);
        }

        return products.stream().map(ProductResponse::from).toList();
    }

    public ProductDetailResponse detail(String slug) {
        Product product = productRepository.findDetailBySlugAndStatus(slug, Product.ProductStatus.PUBLISHED)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Product not found"));
        return ProductDetailResponse.from(product);
    }

    public ProductDetailResponse getAdminProductBySlug(String slug) {
        Product product = productRepository.findDetailBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Product not found"));
        return ProductDetailResponse.from(product);
    }

    public List<ProductResponse> search(String q, String categorySlug) {
        if (q == null || q.isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "Missing search query");
        }

        List<Product> products = (categorySlug == null || categorySlug.isBlank())
                ? productRepository.searchByStatus(Product.ProductStatus.PUBLISHED, q)
                : productRepository.searchByStatusAndCategory(Product.ProductStatus.PUBLISHED, categorySlug, q);

        return products.stream().map(ProductResponse::from).toList();
    }

    public ProductDetailResponse create(CreateProductRequest request) {
        String slug = toSlug(request.name());
        if (productRepository.findDetailBySlugAndStatus(slug, Product.ProductStatus.PUBLISHED).isPresent()) {
            slug = slug + "-" + System.currentTimeMillis();
        }

        Set<Category> categories = new HashSet<>();
        if (request.categoryIds() != null && !request.categoryIds().isEmpty()) {
            categories.addAll(categoryRepository.findAllById(request.categoryIds()));
        }

        Integer stock = request.stock();
        if (request.type() != Product.ProductType.PHYSICAL) {
            stock = null;
        } else {
            if (stock == null || stock < 0) {
                throw new ResponseStatusException(BAD_REQUEST, "Stock must be non-negative for physical products");
            }
        }

        Product product = Product.builder()
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .imageUrl(request.imageUrl())
                .type(request.type())
                .status(request.status())
                .slug(slug)
                .currency(request.currency() != null ? request.currency() : "USD")
                .categories(categories)
                .stock(stock)
                .build();

        // Si es COURSE, se requiere registrar CourseDetails con level y languageCode
        if (request.type() == Product.ProductType.COURSE) {
            var courseReq = request.courseDetails();
            if (courseReq == null || courseReq.level() == null || courseReq.languageCode() == null || courseReq.languageCode().isBlank()) {
                throw new ResponseStatusException(BAD_REQUEST, "CourseDetails requires level and languageCode for course products");
            }
            CourseDetails details = CourseDetails.builder()
                    .product(product)
                    .level(courseReq.level())
                    .languageCode(courseReq.languageCode())
                    .totalLessons(courseReq.totalLessons())
                    .totalDurationMinutes(courseReq.totalDurationMinutes())
                    .requirements(courseReq.requirements())
                    .whatYouWillLearn(courseReq.whatYouWillLearn())
                    .targetAudience(courseReq.targetAudience())
                    .previewVideoAssetId(courseReq.previewVideoAssetId())
                    .build();
            product.setCourseDetails(details);
        } else {
            if (request.courseDetails() != null) {
                throw new ResponseStatusException(BAD_REQUEST, "CourseDetails provided for non-course product");
            }
        }

        return ProductDetailResponse.from(productRepository.save(product));
    }

    private String toSlug(String input) {
        String nowhitespace = WHITESPACE.matcher(input).replaceAll("-");
        String normalized = Normalizer.normalize(nowhitespace, Normalizer.Form.NFD);
        String slug = NONLATIN.matcher(normalized).replaceAll("");
        return slug.toLowerCase(Locale.ENGLISH);
    }

    // Actualiza producto, categorías y detalles de curso (si corresponde)
    public ProductDetailResponse update(UUID id, UpdateProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Product not found"));

        if (request.name() != null) product.setName(request.name());
        if (request.description() != null) product.setDescription(request.description());
        if (request.price() != null) product.setPrice(request.price());
        if (request.currency() != null) product.setCurrency(request.currency());
        if (request.imageUrl() != null) product.setImageUrl(request.imageUrl());
        if (request.status() != null) product.setStatus(request.status());

        Product.ProductType newType = request.type() != null ? request.type() : product.getType();

        Integer stock = request.stock();
        if (newType != Product.ProductType.PHYSICAL) {
            product.setStock(null);
        } else {
            if (stock != null && stock < 0) {
                throw new ResponseStatusException(BAD_REQUEST, "Stock must be non-negative for physical products");
            }
            if (stock != null) {
                product.setStock(stock);
            }
        }

        if (request.categoryIds() != null) {
            Set<Category> categories = new HashSet<>(categoryRepository.findAllById(request.categoryIds()));
            product.setCategories(categories);
        }

        // Manejo de detalles de curso
        if (newType == Product.ProductType.COURSE) {
            var courseReq = request.courseDetails();
            if (product.getCourseDetails() == null) {
                if (courseReq == null || courseReq.level() == null || courseReq.languageCode() == null || courseReq.languageCode().isBlank()) {
                    throw new ResponseStatusException(BAD_REQUEST, "CourseDetails requires level and languageCode for course products");
                }
                CourseDetails details = CourseDetails.builder()
                        .product(product)
                        .level(courseReq.level())
                        .languageCode(courseReq.languageCode())
                        .totalLessons(courseReq.totalLessons())
                        .totalDurationMinutes(courseReq.totalDurationMinutes())
                        .requirements(courseReq.requirements())
                        .whatYouWillLearn(courseReq.whatYouWillLearn())
                        .targetAudience(courseReq.targetAudience())
                        .previewVideoAssetId(courseReq.previewVideoAssetId())
                        .build();
                product.setCourseDetails(details);
            } else {
                if (courseReq != null) {
                    if (courseReq.level() != null) product.getCourseDetails().setLevel(courseReq.level());
                    if (courseReq.languageCode() != null && !courseReq.languageCode().isBlank()) product.getCourseDetails().setLanguageCode(courseReq.languageCode());
                    product.getCourseDetails().setTotalLessons(courseReq.totalLessons());
                    product.getCourseDetails().setTotalDurationMinutes(courseReq.totalDurationMinutes());
                    product.getCourseDetails().setRequirements(courseReq.requirements());
                    product.getCourseDetails().setWhatYouWillLearn(courseReq.whatYouWillLearn());
                    product.getCourseDetails().setTargetAudience(courseReq.targetAudience());
                    product.getCourseDetails().setPreviewVideoAssetId(courseReq.previewVideoAssetId());
                }
            }
        } else {
            if (request.courseDetails() != null) {
                throw new ResponseStatusException(BAD_REQUEST, "CourseDetails provided for non-course product");
            }
            if (product.getCourseDetails() != null) {
                product.setCourseDetails(null);
            }
        }

        if (request.type() != null) {
            product.setType(request.type());
        }

        Product saved = productRepository.save(product);
        return ProductDetailResponse.from(saved);
    }
}
