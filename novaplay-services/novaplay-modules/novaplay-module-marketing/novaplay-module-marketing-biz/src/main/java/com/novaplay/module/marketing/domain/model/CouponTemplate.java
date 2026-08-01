package com.novaplay.module.marketing.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.CouponTemplateStatus;
import com.novaplay.module.marketing.domain.enums.CouponType;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import com.novaplay.module.marketing.domain.enums.ScopeType;
import com.novaplay.module.marketing.domain.enums.ValidType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CouponTemplate {
    private Long id;
    private String templateCode;
    private String templateName;
    private CouponType couponType;
    private long discountValue;
    private long thresholdAmount;
    private Long maxDiscountAmount;
    private ValidType validType;
    private Integer validDays;
    private LocalDateTime validStartAt;
    private LocalDateTime validEndAt;
    private ScopeType scopeType;
    private String scopeIds;
    private CouponTemplateStatus status;
    private String description;
    private String extJson;

    public static CouponTemplate create(String templateCode, String templateName, CouponType couponType,
                                        long discountValue, long thresholdAmount, ValidType validType,
                                        ScopeType scopeType) {
        return CouponTemplate.builder()
                .templateCode(templateCode)
                .templateName(templateName)
                .couponType(couponType)
                .discountValue(discountValue)
                .thresholdAmount(thresholdAmount)
                .validType(validType == null ? ValidType.FIXED_DAYS : validType)
                .scopeType(scopeType == null ? ScopeType.ALL : scopeType)
                .status(CouponTemplateStatus.DRAFT)
                .build();
    }

    public void update(String templateName, long discountValue, long thresholdAmount, Long maxDiscountAmount,
                       ValidType validType, Integer validDays, LocalDateTime validStartAt, LocalDateTime validEndAt,
                       ScopeType scopeType, String scopeIds, String description, String extJson) {
        assertMutable();
        if (templateName != null) this.templateName = templateName;
        this.discountValue = discountValue;
        this.thresholdAmount = thresholdAmount;
        this.maxDiscountAmount = maxDiscountAmount;
        if (validType != null) this.validType = validType;
        this.validDays = validDays;
        this.validStartAt = validStartAt;
        this.validEndAt = validEndAt;
        if (scopeType != null) this.scopeType = scopeType;
        if (scopeIds != null) this.scopeIds = scopeIds;
        if (description != null) this.description = description;
        if (extJson != null) this.extJson = extJson;
    }

    public void enable() {
        if (status == CouponTemplateStatus.DISABLED) {
            status = CouponTemplateStatus.ENABLED;
            return;
        }
        if (status != CouponTemplateStatus.DRAFT) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        status = CouponTemplateStatus.ENABLED;
    }

    public void disable() {
        if (status == CouponTemplateStatus.DISABLED) {
            return;
        }
        status = CouponTemplateStatus.DISABLED;
    }

    public LocalDateTime resolveExpireAt(LocalDateTime claimedAt) {
        if (validType == ValidType.FIXED_RANGE) {
            return validEndAt;
        }
        if (validDays == null || claimedAt == null) {
            return null;
        }
        return claimedAt.plusDays(validDays);
    }

    public boolean isEnabled() {
        return status == CouponTemplateStatus.ENABLED;
    }

    private void assertMutable() {
        if (status == CouponTemplateStatus.DISABLED) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
    }
}
