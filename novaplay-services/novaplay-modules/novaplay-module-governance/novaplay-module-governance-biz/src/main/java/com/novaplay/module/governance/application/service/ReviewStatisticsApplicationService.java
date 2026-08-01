package com.novaplay.module.governance.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.governance.domain.enums.ReviewStatus;
import com.novaplay.module.governance.domain.event.ReviewStatisticsChangedEvent;
import com.novaplay.module.governance.domain.gateway.ReviewCacheGateway;
import com.novaplay.module.governance.domain.model.Review;
import com.novaplay.module.governance.domain.model.ReviewStatistics;
import com.novaplay.module.governance.domain.repository.ReviewRepository;
import com.novaplay.module.governance.domain.repository.ReviewSearchCriteria;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewStatisticsApplicationService {

    private final ReviewRepository reviewRepository;
    private final ReviewCacheGateway cacheGateway;
    private final DomainEventPublisher eventPublisher;

    public void recalculate(Long reviewId, Long companionId, Long studioId, String eventType) {
        Long targetCompanionId = companionId;
        Long targetStudioId = studioId;
        if (targetCompanionId == null && targetStudioId == null && reviewId != null) {
            var review = reviewRepository.findById(reviewId);
            if (review.isPresent()) {
                targetCompanionId = review.get().getCompanionId();
                targetStudioId = review.get().getStudioId();
            }
        }
        if (targetCompanionId != null) {
            ReviewStatistics stats = computeCompanionStats(targetCompanionId);
            cacheGateway.putStatistics(stats);
            eventPublisher.publish(new ReviewStatisticsChangedEvent("COMPANION", targetCompanionId,
                    stats.getAvgRating(), stats.getReviewCount()));
        }
        if (targetStudioId != null) {
            ReviewStatistics stats = computeStudioStats(targetStudioId);
            cacheGateway.putStatistics(stats);
            eventPublisher.publish(new ReviewStatisticsChangedEvent("STUDIO", targetStudioId,
                    stats.getAvgRating(), stats.getReviewCount()));
        }
    }

    public ReviewStatistics computeCompanionStats(Long companionId) {
        ReviewSearchCriteria criteria = ReviewSearchCriteria.builder()
                .companionId(companionId).status(ReviewStatus.APPROVED).build();
        List<Review> reviews = reviewRepository.search(criteria, 0, 10000);
        return buildStats("COMPANION", companionId, reviews);
    }

    public ReviewStatistics computeStudioStats(Long studioId) {
        ReviewSearchCriteria criteria = ReviewSearchCriteria.builder()
                .studioId(studioId).status(ReviewStatus.APPROVED).build();
        List<Review> reviews = reviewRepository.search(criteria, 0, 10000);
        return buildStats("STUDIO", studioId, reviews);
    }

    private ReviewStatistics buildStats(String targetType, Long targetId, List<Review> reviews) {
        long count = reviews.size();
        if (count == 0) {
            return ReviewStatistics.builder()
                    .targetType(targetType).targetId(targetId)
                    .avgRating(BigDecimal.ZERO).reviewCount(0L)
                    .goodRate(BigDecimal.ZERO).build();
        }
        BigDecimal total = reviews.stream()
                .map(Review::getOverallScore)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal avg = total.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
        long goodCount = reviews.stream()
                .filter(r -> r.getOverallScore().compareTo(BigDecimal.valueOf(4)) >= 0).count();
        BigDecimal goodRate = BigDecimal.valueOf(goodCount)
                .divide(BigDecimal.valueOf(count), 4, RoundingMode.HALF_UP);
        return ReviewStatistics.builder()
                .targetType(targetType).targetId(targetId)
                .avgRating(avg).reviewCount(count).goodRate(goodRate)
                .lastReviewAt(reviews.get(0).getApprovedAt())
                .build();
    }
}
