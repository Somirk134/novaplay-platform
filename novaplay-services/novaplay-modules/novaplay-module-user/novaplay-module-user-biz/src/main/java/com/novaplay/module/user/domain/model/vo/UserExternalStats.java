package com.novaplay.module.user.domain.model.vo;

/**
 * Homepage statistics owned by other domains (接单/完成订单/评价/评分/获赞),
 * fetched through {@code HomepageStatsGateway}.
 */
public record UserExternalStats(
        long orderCount,
        long completedOrderCount,
        long reviewCount,
        double rating,
        long likeCount) {

    public static UserExternalStats zero() {
        return new UserExternalStats(0, 0, 0, 0.0, 0);
    }
}
