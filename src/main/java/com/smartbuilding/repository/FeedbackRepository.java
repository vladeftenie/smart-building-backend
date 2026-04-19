package com.smartbuilding.repository;

import com.smartbuilding.entity.Feedback;
import com.smartbuilding.enums.FeedbackCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface FeedbackRepository extends JpaRepository<Feedback, UUID> {

    Page<Feedback> findByUserId(UUID userId, Pageable pageable);

    Page<Feedback> findByCategory(FeedbackCategory category, Pageable pageable);

    Page<Feedback> findByRatingGreaterThanEqual(Integer rating, Pageable pageable);
}
