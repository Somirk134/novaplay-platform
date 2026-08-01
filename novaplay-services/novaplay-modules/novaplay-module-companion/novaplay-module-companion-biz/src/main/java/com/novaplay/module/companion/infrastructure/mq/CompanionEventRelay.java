package com.novaplay.module.companion.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.companion.api.event.CompanionEventTopics;
import com.novaplay.module.companion.domain.event.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CompanionEventRelay {

    private final ObjectProvider<MqPublisher> mqPublisherProvider;

    @EventListener
    public void on(CompanionApplySubmittedEvent e) { relay(CompanionEventTopics.APPLY_SUBMITTED, e); }
    @EventListener
    public void on(CompanionApprovedEvent e) { relay(CompanionEventTopics.CERTIFIED, e); }
    @EventListener
    public void on(CompanionRejectedEvent e) { relay(CompanionEventTopics.REJECTED, e); }
    @EventListener
    public void on(CompanionServiceChangedEvent e) { relay(CompanionEventTopics.SERVICE_CHANGED, e); }
    @EventListener
    public void on(CompanionPriceChangedEvent e) { relay(CompanionEventTopics.PRICE_CHANGED, e); }
    @EventListener
    public void on(CompanionGameChangedEvent e) { relay(CompanionEventTopics.GAME_CHANGED, e); }
    @EventListener
    public void on(CompanionSkillChangedEvent e) { relay(CompanionEventTopics.SKILL_CHANGED, e); }
    @EventListener
    public void on(CompanionOnlineChangedEvent e) { relay(CompanionEventTopics.ONLINE_CHANGED, e); }
    @EventListener
    public void on(CompanionAcceptChangedEvent e) { relay(CompanionEventTopics.ACCEPT_CHANGED, e); }
    @EventListener
    public void on(CompanionScheduleChangedEvent e) { relay(CompanionEventTopics.SCHEDULE_CHANGED, e); }
    @EventListener
    public void on(CompanionQuitEvent e) { relay(CompanionEventTopics.QUIT, e); }

    private void relay(String routingKey, Object event) {
        MqPublisher publisher = mqPublisherProvider.getIfAvailable();
        if (publisher == null) {
            log.debug("MqPublisher unavailable, skip relaying to {}", routingKey);
            return;
        }
        try {
            String type = event.getClass().getSimpleName();
            publisher.publishDomainEvent(routingKey, EventEnvelope.of(type, event));
        } catch (Exception ex) {
            log.error("Failed to relay to {}", routingKey, ex);
        }
    }
}
