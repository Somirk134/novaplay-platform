package com.novaplay.module.payment.infrastructure.mq;

import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.payment.api.event.PaymentEventTopics;
import com.novaplay.module.payment.domain.event.PaymentSuccessEvent;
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
class PaymentEventRelayTest {

    @Mock private ObjectProvider<MqPublisher> mqPublisherProvider;
    @Mock private MqPublisher mqPublisher;
    @InjectMocks private PaymentEventRelay relay;

    @Test
    @DisplayName("relays PaymentSuccessEvent to MQ")
    void relaySuccess() {
        when(mqPublisherProvider.getIfAvailable()).thenReturn(mqPublisher);
        relay.on(new PaymentSuccessEvent(1L, "P001", 10L, 100L, 1000L));
        verify(mqPublisher).publishDomainEvent(eq(PaymentEventTopics.SUCCESS), org.mockito.ArgumentMatchers.any());
    }
}
