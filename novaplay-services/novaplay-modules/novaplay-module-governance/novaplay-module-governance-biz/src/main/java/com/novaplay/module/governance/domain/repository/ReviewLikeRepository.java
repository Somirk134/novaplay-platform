package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.model.ReviewLike;
import java.util.Optional;

public interface ReviewLikeRepository {
    ReviewLike save(ReviewLike like);
    void delete(Long id);
    Optional<ReviewLike> findByReviewIdAndUserId(Long reviewId, Long userId);
    boolean exists(Long reviewId, Long userId);
    long countByReviewId(Long reviewId);
}
