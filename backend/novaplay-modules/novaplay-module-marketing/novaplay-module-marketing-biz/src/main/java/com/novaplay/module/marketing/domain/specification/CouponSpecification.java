package com.novaplay.module.marketing.domain.specification;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import com.novaplay.module.marketing.domain.model.CouponIssue;
import com.novaplay.module.marketing.domain.model.CouponTemplate;
import com.novaplay.module.marketing.domain.model.UserCoupon;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Set;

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

    public static void assertApplicable(UserCoupon coupon, long orderAmount, Set<Long> gameIds,
                                        Set<Long> companionIds, LocalDateTime now) {
        if (coupon == null || !coupon.isAvailable(now)) {
            throw new BusinessException(MarketingErrorCode.COUPON_NOT_APPLICABLE);
        }
        if (orderAmount <= 0) {
            throw new BusinessException(MarketingErrorCode.COUPON_NOT_APPLICABLE);
        }
        if (gameIds != null && !gameIds.isEmpty() && companionIds != null && !companionIds.isEmpty()) {
            return;
        }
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
            default -> scopeIds != null && !scopeIds.isEmpty();
        };
    }
}
