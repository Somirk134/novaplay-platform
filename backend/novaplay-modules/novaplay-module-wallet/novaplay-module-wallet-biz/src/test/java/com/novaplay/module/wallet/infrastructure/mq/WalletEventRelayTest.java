package com.novaplay.module.wallet.infrastructure.mq;

import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.wallet.api.event.WalletEventTopics;
import com.novaplay.module.wallet.domain.event.WalletCreatedEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WalletEventRelayTest {
    @Mock private MqPublisher mqPublisher;
    @Mock private ObjectProvider<MqPublisher> provider;

    @Test
    @DisplayName("relays WalletCreatedEvent to MQ")
    void relayCreated() {
        when(provider.getIfAvailable()).thenReturn(mqPublisher);
        WalletEventRelay relay = new WalletEventRelay(provider);
        relay.on(new WalletCreatedEvent(1L, 100L, "USER"));
        verify(mqPublisher).publishDomainEvent(eq(WalletEventTopics.CREATED), org.mockito.ArgumentMatchers.any());
    }
}
