package com.store.features.courses.repository;

import com.store.features.courses.entity.CourseDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CourseDetailsRepository extends JpaRepository<CourseDetails, UUID> {
}
