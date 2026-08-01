package com.novaplay.module.marketing.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class CouponRedeemedDomainEvent extends AbstractDomainEvent {
    private final Long userCouponId;
    private final Long userId;
    private final Long orderId;
    private final long discountAmount;

    public CouponRedeemedDomainEvent(Long userCouponId, Long userId, Long orderId, long discountAmount) {
        this.userCouponId = userCouponId;
        this.userId = userId;
        this.orderId = orderId;
        this.discountAmount = discountAmount;
    }

    @Override public String getAggregateId() { return String.valueOf(userCouponId); }
    @Override public String getAggregateType() { return "UserCoupon"; }
}
