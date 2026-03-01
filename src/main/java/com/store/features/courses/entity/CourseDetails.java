package com.store.features.courses.entity;

import com.store.features.products.entity.Product;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "course_details")
public class CourseDetails {

    @Id
    @Column(name = "product_id")
    private UUID productId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "product_id")
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CourseLevel level;

    @Column(name = "language_code", nullable = false, length = 10)
    private String languageCode;

    @Column(name = "total_lessons")
    private Integer totalLessons;

    @Column(name = "total_duration_minutes")
    private Integer totalDurationMinutes;

    @Column(columnDefinition = "text")
    private String requirements;

    @Column(name = "what_you_will_learn", columnDefinition = "text")
    private String whatYouWillLearn;

    @Column(name = "target_audience", columnDefinition = "text")
    private String targetAudience;

    @Column(name = "preview_video_asset_id", length = 255)
    private String previewVideoAssetId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public enum CourseLevel {
        BASIC, INTERMEDIATE, ADVANCED
    }
}
