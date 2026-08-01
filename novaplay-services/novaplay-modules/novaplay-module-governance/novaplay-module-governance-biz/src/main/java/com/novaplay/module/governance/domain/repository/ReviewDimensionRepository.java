package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.model.ReviewDimension;
import java.util.List;

public interface ReviewDimensionRepository {
    void saveBatch(Long reviewId, List<ReviewDimension> dimensions);
    List<ReviewDimension> findByReviewId(Long reviewId);
}
