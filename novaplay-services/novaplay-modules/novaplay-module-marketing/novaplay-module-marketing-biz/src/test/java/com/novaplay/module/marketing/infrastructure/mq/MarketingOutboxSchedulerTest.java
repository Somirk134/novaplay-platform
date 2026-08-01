package com.novaplay.module.marketing.infrastructure.mq;

import com.novaplay.module.marketing.domain.enums.OutboxStatus;
import com.novaplay.module.marketing.domain.model.MarketingOutboxEvent;
import com.novaplay.module.marketing.domain.repository.OutboxRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MarketingOutboxSchedulerTest {

    @Mock private OutboxRepository outboxRepository;
    @Mock private MarketingOutboxRelay outboxRelay;
    @InjectMocks private MarketingOutboxScheduler scheduler;

    @Test void pollRelaysPending() {
        MarketingOutboxEvent event = MarketingOutboxEvent.builder().eventId("e1").eventType("CouponClaimed")
                .routingKey("marketing.coupon.claimed").payload("{}").status(OutboxStatus.PENDING).retryCount(0).build();
        MarketingOutboxEvent dead = MarketingOutboxEvent.builder().eventId("e2").eventType("CouponClaimed")
                .routingKey("marketing.coupon.claimed").payload("{}").status(OutboxStatus.PENDING).retryCount(3).build();
        when(outboxRepository.findPending(any(), eq(50))).thenReturn(List.of(event, dead));
        when(outboxRelay.relay(event)).thenReturn(true);
        scheduler.poll();
        verify(outboxRelay).relay(event);
        verify(outboxRepository).update(event);
        verify(outboxRelay, never()).relay(dead);
    }
}
