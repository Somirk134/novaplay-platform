package com.novaplay.module.companion.infrastructure.gateway;

import com.novaplay.module.companion.domain.gateway.SocialStatisticsGateway;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class StubSocialStatisticsGateway implements SocialStatisticsGateway {
    @Override
    public BigDecimal getAvgRating(Long companionId) { return new BigDecimal("5.00"); }
    @Override
    public int getReviewCount(Long companionId) { return 0; }

    @Override
    public int getFavoriteCount(Long companionId) { return 0; }

    @Override
    public int getFollowCount(Long companionId) { return 0; }

    @Override
    public int getViewCount(Long companionId) { return 0; }
}
