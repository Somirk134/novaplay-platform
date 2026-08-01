package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.model.ReviewReport;
import java.util.Optional;

public interface ReviewReportRepository {
    ReviewReport save(ReviewReport report);
    Optional<ReviewReport> findById(Long reportId);
    Optional<ReviewReport> findByReviewAndReporter(Long reviewId, Long reporterId);
}
