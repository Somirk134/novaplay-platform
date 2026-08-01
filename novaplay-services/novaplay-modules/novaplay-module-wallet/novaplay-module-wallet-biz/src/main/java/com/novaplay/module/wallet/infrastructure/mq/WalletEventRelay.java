package com.novaplay.module.wallet.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.wallet.api.event.WalletEventTopics;
import com.novaplay.module.wallet.domain.event.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class WalletEventRelay {
    private final ObjectProvider<MqPublisher> mqPublisherProvider;

    @EventListener public void on(WalletCreatedEvent e) { relay(WalletEventTopics.CREATED, e); }
    @EventListener public void on(WalletBalanceChangedEvent e) { relay(WalletEventTopics.BALANCE_CHANGED, e); }
    @EventListener public void on(WalletFrozenEvent e) { relay(WalletEventTopics.FROZEN, e); }
    @EventListener public void on(WalletUnfrozenEvent e) { relay(WalletEventTopics.UNFROZEN, e); }
    @EventListener public void on(WithdrawAppliedEvent e) { relay(WalletEventTopics.WITHDRAW_APPLIED, e); }
    @EventListener public void on(WithdrawSuccessEvent e) { relay(WalletEventTopics.WITHDRAW_SUCCESS, e); }
    @EventListener public void on(WithdrawFailedEvent e) { relay(WalletEventTopics.WITHDRAW_FAILED, e); }
    @EventListener public void on(WalletTransactionCreatedEvent e) { relay(WalletEventTopics.TRANSACTION_CREATED, e); }

    private void relay(String routingKey, Object event) {
        MqPublisher publisher = mqPublisherProvider.getIfAvailable();
        if (publisher == null) {
            log.debug("MqPublisher unavailable, skip relaying to {}", routingKey);
            return;
        }
        try {
            publisher.publishDomainEvent(routingKey, EventEnvelope.of(event.getClass().getSimpleName(), event));
        } catch (Exception ex) {
            log.error("Failed to relay to {}", routingKey, ex);
        }
    }
}
