package com.novaplay.module.marketing.domain.factory;

import com.novaplay.module.marketing.domain.enums.CouponType;
import com.novaplay.module.marketing.domain.enums.ScopeType;
import com.novaplay.module.marketing.domain.enums.ValidType;
import com.novaplay.module.marketing.domain.model.CouponIssue;
import com.novaplay.module.marketing.domain.model.CouponTemplate;
import com.novaplay.module.marketing.domain.model.UserCoupon;

import java.time.LocalDateTime;
import java.util.UUID;

public final class CouponFactory {

    private CouponFactory() {
    }

    public static CouponTemplate createTemplate(String templateCode, String templateName, String couponType,
                                                long discountValue, long thresholdAmount, String validType,
                                                String scopeType) {
        return CouponTemplate.create(
                templateCode,
                templateName,
                CouponType.from(couponType),
                discountValue,
                thresholdAmount,
                ValidType.from(validType),
                ScopeType.from(scopeType));
    }

    public static CouponIssue createIssue(String issueCode, Long templateId, int totalCount, int perUserLimit,
                                          LocalDateTime issueStartAt, LocalDateTime issueEndAt) {
        return CouponIssue.create(issueCode, templateId, totalCount, perUserLimit, issueStartAt, issueEndAt);
    }

    public static UserCoupon claimCoupon(Long userId, Long templateId, Long issueId,
                                         LocalDateTime claimedAt, LocalDateTime expireAt) {
        String couponCode = "CU" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
        return UserCoupon.claim(userId, templateId, issueId, couponCode, claimedAt, expireAt);
    }
}
