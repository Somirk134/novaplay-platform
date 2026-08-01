package com.novaplay.module.marketing.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.CouponStatus;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class UserCoupon {
    private Long id;
    private Long userId;
    private Long templateId;
    private Long issueId;
    private String couponCode;
    private CouponStatus status;
    private LocalDateTime claimedAt;
    private LocalDateTime expireAt;
    private LocalDateTime lockedAt;
    private Long lockOrderId;
    private LocalDateTime usedAt;
    private Long usedOrderId;
    private Long discountAmount;
    private String redeemIdempotentKey;

    public static UserCoupon claim(Long userId, Long templateId, Long issueId, String couponCode,
                                   LocalDateTime claimedAt, LocalDateTime expireAt) {
        return UserCoupon.builder()
                .userId(userId)
                .templateId(templateId)
                .issueId(issueId)
                .couponCode(couponCode)
                .status(CouponStatus.AVAILABLE)
                .claimedAt(claimedAt)
                .expireAt(expireAt)
                .build();
    }

    public void lock(Long orderId, LocalDateTime now) {
        assertAvailable(now);
        if (orderId == null) {
            throw new BusinessException(MarketingErrorCode.COUPON_LOCK_FAILED);
        }
        status = CouponStatus.LOCKED;
        lockOrderId = orderId;
        lockedAt = now;
    }

    public void unlock() {
        if (status != CouponStatus.LOCKED) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        status = CouponStatus.AVAILABLE;
        lockOrderId = null;
        lockedAt = null;
    }

    public void redeem(Long orderId, long discountAmount, String idempotentKey, LocalDateTime now) {
        if (status != CouponStatus.LOCKED) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        if (!Objects.equals(lockOrderId, orderId)) {
            throw new BusinessException(MarketingErrorCode.COUPON_LOCK_FAILED);
        }
        if (redeemIdempotentKey != null && redeemIdempotentKey.equals(idempotentKey)) {
            return;
        }
        status = CouponStatus.USED;
        usedOrderId = orderId;
        usedAt = now;
        this.discountAmount = discountAmount;
        redeemIdempotentKey = idempotentKey;
    }

    public void expire(LocalDateTime now) {
        if (status == CouponStatus.USED || status == CouponStatus.CANCELLED) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        status = CouponStatus.EXPIRED;
    }

    public void cancel() {
        if (status == CouponStatus.USED) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        status = CouponStatus.CANCELLED;
        lockOrderId = null;
        lockedAt = null;
    }

    public boolean isAvailable(LocalDateTime now) {
        return status == CouponStatus.AVAILABLE && expireAt != null && !now.isAfter(expireAt);
    }

    private void assertAvailable(LocalDateTime now) {
        if (status != CouponStatus.AVAILABLE) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        if (expireAt != null && now.isAfter(expireAt)) {
            throw new BusinessException(MarketingErrorCode.COUPON_EXPIRED);
        }
    }
}
