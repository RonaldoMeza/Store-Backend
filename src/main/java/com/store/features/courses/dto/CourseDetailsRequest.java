package com.store.features.courses.dto;

import com.store.features.courses.entity.CourseDetails.CourseLevel;

public record CourseDetailsRequest(
        CourseLevel level,
        String languageCode,
        Integer totalLessons,
        Integer totalDurationMinutes,
        String requirements,
        String whatYouWillLearn,
        String targetAudience,
        String previewVideoAssetId
) {}
