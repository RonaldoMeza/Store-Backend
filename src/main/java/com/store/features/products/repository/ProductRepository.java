package com.store.features.products.repository;

import com.store.features.products.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {
        List<Product> findByStatus(Product.ProductStatus status);

        List<Product> findByStatusAndType(Product.ProductStatus status, Product.ProductType type);

        List<Product> findByType(Product.ProductType type);

        @Query("""
                            select distinct p from Product p
                            left join fetch p.categories c
                            left join fetch p.courseDetails cd
                            where p.slug = :slug
                        """)
        Optional<Product> findDetailBySlug(@Param("slug") String slug);

        @Query("""
                            select distinct p from Product p
                            left join fetch p.categories c
                            left join fetch p.courseDetails cd
                            where p.id = :id
                        """)
        Optional<Product> findDetailById(@Param("id") UUID id);

        @Query("""
                            select distinct p from Product p
                            join p.categories c
                            where p.status = :status and c.slug = :categorySlug
                        """)
        List<Product> findByStatusAndCategorySlug(@Param("status") Product.ProductStatus status,
                        @Param("categorySlug") String categorySlug);

        @Query("""
                            select distinct p from Product p
                            join p.categories c
                            where p.status = :status and p.type = :type and c.slug = :categorySlug
                        """)
        List<Product> findByStatusAndTypeAndCategorySlug(@Param("status") Product.ProductStatus status,
                        @Param("type") Product.ProductType type,
                        @Param("categorySlug") String categorySlug);

        @Query("""
                            select distinct p from Product p
                            left join fetch p.categories c
                            left join fetch p.courseDetails cd
                            where p.slug = :slug and p.status = :status
                        """)
        Optional<Product> findDetailBySlugAndStatus(@Param("slug") String slug,
                        @Param("status") Product.ProductStatus status);

        @Query("""
                            select distinct p from Product p
                            where p.status = :status and
                            (lower(p.name) like lower(concat('%', :q, '%')) or lower(p.description) like lower(concat('%', :q, '%')))
                        """)
        List<Product> searchByStatus(@Param("status") Product.ProductStatus status,
                        @Param("q") String q);

        @Query("""
                            select distinct p from Product p
                            join p.categories c
                            where p.status = :status and c.slug = :categorySlug and
                            (lower(p.name) like lower(concat('%', :q, '%')) or lower(p.description) like lower(concat('%', :q, '%')))
                        """)
        List<Product> searchByStatusAndCategory(@Param("status") Product.ProductStatus status,
                        @Param("categorySlug") String categorySlug,
                        @Param("q") String q);

        @Query("""
                            select distinct p from Product p
                            join p.categories c
                            where c.slug = :categorySlug
                        """)
        List<Product> findByCategorySlug(@Param("categorySlug") String categorySlug);

        @Query("""
                            select distinct p from Product p
                            join p.categories c
                            where p.type = :type and c.slug = :categorySlug
                        """)
        List<Product> findByTypeAndCategorySlug(@Param("type") Product.ProductType type,
                        @Param("categorySlug") String categorySlug);
}
