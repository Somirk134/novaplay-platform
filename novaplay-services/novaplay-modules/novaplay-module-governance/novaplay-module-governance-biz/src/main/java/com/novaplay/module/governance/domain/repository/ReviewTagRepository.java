package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.model.ReviewTag;
import java.util.List;

public interface ReviewTagRepository {
    void saveBatch(Long reviewId, List<ReviewTag> tags);
    List<ReviewTag> findByReviewId(Long reviewId);
}
