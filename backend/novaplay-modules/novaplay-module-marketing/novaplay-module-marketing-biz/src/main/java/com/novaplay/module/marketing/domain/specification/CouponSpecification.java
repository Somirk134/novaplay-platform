package com.novaplay.module.marketing.domain.specification;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import com.novaplay.module.marketing.domain.enums.ScopeType;
import com.novaplay.module.marketing.domain.model.CouponIssue;
import com.novaplay.module.marketing.domain.model.CouponTemplate;
import com.novaplay.module.marketing.domain.model.UserCoupon;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

public final class CouponSpecification {

    private CouponSpecification() {
    }

    public static void assertClaimable(CouponIssue issue, CouponTemplate template, LocalDateTime now) {
        if (template == null || !template.isEnabled()) {
            throw new BusinessException(MarketingErrorCode.COUPON_NOT_APPLICABLE);
        }
        if (!issue.isClaimable(now)) {
            throw new BusinessException(MarketingErrorCode.COUPON_STOCK_INSUFFICIENT);
        }
    }

    public static void assertPerUserLimit(long claimedCount, int perUserLimit) {
        if (claimedCount >= perUserLimit) {
            throw new BusinessException(MarketingErrorCode.COUPON_ALREADY_CLAIMED);
        }
    }

    public static void assertApplicable(UserCoupon coupon, CouponTemplate template, long orderAmount,
                                        Set<Long> gameIds, Set<Long> companionIds, LocalDateTime now) {
        if (coupon == null || !coupon.isAvailable(now)) {
            throw new BusinessException(MarketingErrorCode.COUPON_NOT_APPLICABLE);
        }
        if (template == null || !template.isEnabled()) {
            throw new BusinessException(MarketingErrorCode.COUPON_NOT_APPLICABLE);
        }
        if (orderAmount <= 0) {
            throw new BusinessException(MarketingErrorCode.COUPON_NOT_APPLICABLE);
        }
        if (orderAmount < template.getThresholdAmount()) {
            throw new BusinessException(MarketingErrorCode.COUPON_NOT_APPLICABLE);
        }
        assertScopeApplicable(template, gameIds, companionIds);
    }

    public static boolean hasStock(CouponIssue issue) {
        return issue != null && issue.getRemainingCount() > 0;
    }

    public static boolean scopeMatches(CouponTemplate template, Collection<Long> scopeIds) {
        if (template == null || template.getScopeType() == null) {
            return false;
        }
        return switch (template.getScopeType()) {
            case ALL -> true;
            default -> scopeIds != null && !scopeIds.isEmpty()
                    && !Collections.disjoint(parseScopeIds(template.getScopeIds()), scopeIds);
        };
    }

    private static void assertScopeApplicable(CouponTemplate template, Set<Long> gameIds, Set<Long> companionIds) {
        ScopeType scopeType = template.getScopeType() == null ? ScopeType.ALL : template.getScopeType();
        Set<Long> templateScopeIds = parseScopeIds(template.getScopeIds());
        switch (scopeType) {
            case ALL -> { }
            case GAME -> {
                if (gameIds == null || gameIds.isEmpty() || Collections.disjoint(templateScopeIds, gameIds)) {
                    throw new BusinessException(MarketingErrorCode.COUPON_NOT_APPLICABLE);
                }
            }
            case COMPANION -> {
                if (companionIds == null || companionIds.isEmpty()
                        || Collections.disjoint(templateScopeIds, companionIds)) {
                    throw new BusinessException(MarketingErrorCode.COUPON_NOT_APPLICABLE);
                }
            }
            case SERVICE -> {
                Set<Long> requestScopeIds = unionScopeIds(gameIds, companionIds);
                if (requestScopeIds.isEmpty() || Collections.disjoint(templateScopeIds, requestScopeIds)) {
                    throw new BusinessException(MarketingErrorCode.COUPON_NOT_APPLICABLE);
                }
            }
        }
        if (scopeType == ScopeType.ALL && templateScopeIds.isEmpty()) {
            return;
        }
        if (scopeType == ScopeType.ALL && !templateScopeIds.isEmpty()) {
            Set<Long> requestScopeIds = unionScopeIds(gameIds, companionIds);
            if (!requestScopeIds.isEmpty() && Collections.disjoint(templateScopeIds, requestScopeIds)) {
                throw new BusinessException(MarketingErrorCode.COUPON_NOT_APPLICABLE);
            }
        }
    }

    private static Set<Long> unionScopeIds(Set<Long> gameIds, Set<Long> companionIds) {
        if ((gameIds == null || gameIds.isEmpty()) && (companionIds == null || companionIds.isEmpty())) {
            return Set.of();
        }
        return java.util.stream.Stream.concat(
                        gameIds == null ? java.util.stream.Stream.empty() : gameIds.stream(),
                        companionIds == null ? java.util.stream.Stream.empty() : companionIds.stream())
                .collect(Collectors.toSet());
    }

    private static Set<Long> parseScopeIds(String scopeIds) {
        if (scopeIds == null || scopeIds.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(scopeIds.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(Long::valueOf)
                .collect(Collectors.toSet());
    }
}
