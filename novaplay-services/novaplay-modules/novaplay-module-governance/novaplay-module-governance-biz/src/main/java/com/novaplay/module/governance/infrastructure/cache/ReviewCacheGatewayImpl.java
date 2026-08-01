package com.novaplay.module.governance.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.governance.application.support.ReviewCacheKeys;
import com.novaplay.module.governance.domain.gateway.ReviewCacheGateway;
import com.novaplay.module.governance.domain.model.ReviewStatistics;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ReviewCacheGatewayImpl implements ReviewCacheGateway {

    private final CacheService cacheService;

    @Override
    public void evictDetail(Long reviewId) {
        cacheService.delete(ReviewCacheKeys.detail(reviewId));
    }

    @Override
    public void evictList(Long companionId, Long studioId, Long userId) {
        if (companionId != null) {
            cacheService.delete(ReviewCacheKeys.hot(companionId));
        }
    }

    @Override
    public void evictStatistics(String targetType, Long targetId) {
        cacheService.delete(ReviewCacheKeys.statistics(targetType, targetId));
    }

    @Override
    public void evictLike(Long reviewId, Long userId) {
        cacheService.delete(ReviewCacheKeys.likeCount(reviewId));
        if (userId != null) cacheService.delete(ReviewCacheKeys.likeUser(userId));
    }

    @Override
    public void evictReply(Long reviewId) {
        cacheService.delete(ReviewCacheKeys.reply(reviewId));
    }

    @Override
    public void evictReportPending(Long reviewId) {
        cacheService.delete(ReviewCacheKeys.reportPending(reviewId));
    }

    @Override
    public void putStatistics(ReviewStatistics statistics) {
        cacheService.set(ReviewCacheKeys.statistics(statistics.getTargetType(), statistics.getTargetId()),
                statistics, ReviewCacheKeys.STATISTICS_TTL);
    }

    @Override
    public Optional<ReviewStatistics> getStatistics(String targetType, Long targetId) {
        return cacheService.get(ReviewCacheKeys.statistics(targetType, targetId), ReviewStatistics.class);
    }
}
