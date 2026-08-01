package com.novaplay.module.marketing.domain.event;

import com.novaplay.module.marketing.domain.enums.MembershipStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DomainEventsCoverageTest {
    @Test void allEvents() {
        assertEquals("1", new CouponClaimedDomainEvent(1L, 2L, 3L).getAggregateId());
        assertEquals("UserCoupon", new CouponClaimedDomainEvent(1L, 2L, 3L).getAggregateType());
        assertEquals("UserCoupon", new CouponRedeemedDomainEvent(1L, 2L, 3L, 100L).getAggregateType());
        assertEquals("Membership", new MembershipChangedDomainEvent(1L, 2L, "GOLD", MembershipStatus.ACTIVE).getAggregateType());
        assertEquals("TaskRecord", new TaskCompletedDomainEvent(1L, 2L, 3L).getAggregateType());
        assertEquals("CheckInRecord", new CheckInCompletedDomainEvent(1L, 5, 10L).getAggregateType());
        assertEquals("InviteRecord", new InviteSucceededDomainEvent(1L, 2L, 3L).getAggregateType());
        assertEquals("PointAccount", new PointChangedDomainEvent(1L, 10L, 100L).getAggregateType());
    }
}
