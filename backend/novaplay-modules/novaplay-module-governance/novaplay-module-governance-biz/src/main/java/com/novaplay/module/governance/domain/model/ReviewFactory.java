package com.novaplay.module.governance.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class ReviewFactory {

    private ReviewFactory() {
    }

    public static Review createPending(Long orderId, Long userId, Long companionId, Long studioId,
                                       BigDecimal overallScore, String content, boolean anonymous,
                                       List<ReviewDimension> dimensions, List<ReviewTag> tags,
                                       List<ReviewMedia> media, LocalDateTime now) {
        return Review.create(orderId, userId, companionId, studioId, overallScore, content, anonymous,
                dimensions, tags, media, now);
    }
}
