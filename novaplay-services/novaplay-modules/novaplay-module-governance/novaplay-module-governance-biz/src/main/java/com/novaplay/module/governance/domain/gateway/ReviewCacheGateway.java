package com.novaplay.module.governance.domain.gateway;

import com.novaplay.module.governance.domain.model.ReviewStatistics;
import java.util.Optional;

public interface ReviewCacheGateway {
    void evictDetail(Long reviewId);
    void evictList(Long companionId, Long studioId, Long userId);
    void evictStatistics(String targetType, Long targetId);
    void evictLike(Long reviewId, Long userId);
    void evictReply(Long reviewId);
    void evictReportPending(Long reviewId);
    void putStatistics(ReviewStatistics statistics);
    Optional<ReviewStatistics> getStatistics(String targetType, Long targetId);
}
