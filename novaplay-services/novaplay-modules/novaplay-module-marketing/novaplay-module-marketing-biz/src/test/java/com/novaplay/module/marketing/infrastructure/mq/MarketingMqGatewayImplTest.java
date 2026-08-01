package com.novaplay.module.marketing.infrastructure.mq;

import com.novaplay.module.marketing.domain.enums.MembershipStatus;
import com.novaplay.module.marketing.domain.event.*;
import com.novaplay.module.marketing.domain.model.MarketingOutboxEvent;
import com.novaplay.module.marketing.domain.repository.OutboxRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MarketingMqGatewayImplTest {

    @Mock private OutboxRepository outboxRepository;
    @InjectMocks private MarketingMqGatewayImpl gateway;

    @Test void publishAllEvents() {
        when(outboxRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        gateway.publishCouponClaimed(new CouponClaimedDomainEvent(1L, 2L, 3L));
        gateway.publishCouponRedeemed(new CouponRedeemedDomainEvent(1L, 2L, 3L, 100L));
        gateway.publishMembershipChanged(new MembershipChangedDomainEvent(1L, 2L, "GOLD", MembershipStatus.ACTIVE));
        gateway.publishTaskCompleted(new TaskCompletedDomainEvent(1L, 2L, 3L));
        gateway.publishCheckInCompleted(new CheckInCompletedDomainEvent(1L, 5, 10L));
        gateway.publishInviteSucceeded(new InviteSucceededDomainEvent(1L, 2L, 3L));
        gateway.publishPointChanged(new PointChangedDomainEvent(1L, 10L, 100L));
        verify(outboxRepository, times(7)).save(any(MarketingOutboxEvent.class));
    }
}
