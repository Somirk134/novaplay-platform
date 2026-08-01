package com.novaplay.module.marketing.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class CouponClaimedDomainEvent extends AbstractDomainEvent {
    private final Long userCouponId;
    private final Long userId;
    private final Long issueId;

    public CouponClaimedDomainEvent(Long userCouponId, Long userId, Long issueId) {
        this.userCouponId = userCouponId;
        this.userId = userId;
        this.issueId = issueId;
    }

    @Override public String getAggregateId() { return String.valueOf(userCouponId); }
    @Override public String getAggregateType() { return "UserCoupon"; }
}
