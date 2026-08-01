package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.model.ReviewMedia;
import java.util.List;

public interface ReviewMediaRepository {
    void saveBatch(Long reviewId, List<ReviewMedia> media);
    List<ReviewMedia> findByReviewId(Long reviewId);
    void softDeleteByReviewId(Long reviewId);
}
