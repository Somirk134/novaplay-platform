package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.model.Review;
import java.util.List;
import java.util.Optional;

public interface ReviewRepository {
    Optional<Review> findById(Long id);
    Optional<Review> findByOrderId(Long orderId);
    Review save(Review review);
    void update(Review review);
    List<Review> search(ReviewSearchCriteria criteria, int offset, int limit);
    long count(ReviewSearchCriteria criteria);
    boolean existsByOrderId(Long orderId);
}
