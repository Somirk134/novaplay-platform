package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.model.ReviewAppend;
import java.util.Optional;

public interface ReviewAppendRepository {
    ReviewAppend save(ReviewAppend append);
    Optional<ReviewAppend> findByReviewId(Long reviewId);
}
