package com.novaplay.module.companion.domain.gateway;

import java.math.BigDecimal;

public interface SocialStatisticsGateway {
    BigDecimal getAvgRating(Long companionId);
    int getReviewCount(Long companionId);
    int getFavoriteCount(Long companionId);
    int getFollowCount(Long companionId);
    int getViewCount(Long companionId);
}
