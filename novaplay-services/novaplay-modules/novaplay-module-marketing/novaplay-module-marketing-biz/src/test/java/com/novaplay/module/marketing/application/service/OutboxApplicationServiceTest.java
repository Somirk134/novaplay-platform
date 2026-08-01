package com.novaplay.module.marketing.application.service;

import com.novaplay.module.marketing.api.event.MarketingEventTopics;
import com.novaplay.module.marketing.domain.model.MarketingOutboxEvent;
import com.novaplay.module.marketing.domain.repository.OutboxRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutboxApplicationServiceTest {

    @Mock private OutboxRepository outboxRepository;
    @InjectMocks private OutboxApplicationService service;

    @Test void enqueue() {
        when(outboxRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        service.enqueue("CouponClaimed", MarketingEventTopics.COUPON_CLAIMED,
                "UserCoupon", "1", Map.of("userCouponId", 1L));
        ArgumentCaptor<MarketingOutboxEvent> captor = ArgumentCaptor.forClass(MarketingOutboxEvent.class);
        verify(outboxRepository).save(captor.capture());
        assertEquals("CouponClaimed", captor.getValue().getEventType());
        assertEquals(MarketingEventTopics.COUPON_CLAIMED, captor.getValue().getRoutingKey());
        assertEquals("UserCoupon", captor.getValue().getAggregateType());
        assertNotNull(captor.getValue().getEventId());
    }
}
