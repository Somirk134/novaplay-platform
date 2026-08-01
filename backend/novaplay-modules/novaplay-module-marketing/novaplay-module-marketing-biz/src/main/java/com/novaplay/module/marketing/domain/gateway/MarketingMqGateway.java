package com.novaplay.module.marketing.domain.gateway;

import com.novaplay.module.marketing.domain.event.*;

public interface MarketingMqGateway {

    void publishCouponClaimed(CouponClaimedDomainEvent event);

    void publishCouponRedeemed(CouponRedeemedDomainEvent event);

    void publishMembershipChanged(MembershipChangedDomainEvent event);

    void publishTaskCompleted(TaskCompletedDomainEvent event);

    void publishCheckInCompleted(CheckInCompletedDomainEvent event);

    void publishInviteSucceeded(InviteSucceededDomainEvent event);

    void publishPointChanged(PointChangedDomainEvent event);
}
