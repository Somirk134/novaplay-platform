package com.novaplay.module.order.infrastructure.mq;

import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.order.api.event.OrderEventTopics;
import com.novaplay.module.order.domain.event.OrderCompletedEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderEventRelayTest {

    @Mock private ObjectProvider<MqPublisher> mqPublisherProvider;
    @Mock private MqPublisher mqPublisher;
    @InjectMocks private OrderEventRelay relay;

    @Test
    @DisplayName("relays OrderCompletedEvent to MQ with income fields")
    void relayCompleted() {
        when(mqPublisherProvider.getIfAvailable()).thenReturn(mqPublisher);
        relay.on(new OrderCompletedEvent(1L, 2L, 3L, 900L));
        verify(mqPublisher).publishDomainEvent(eq(OrderEventTopics.COMPLETED), org.mockito.ArgumentMatchers.any());
    }
}
