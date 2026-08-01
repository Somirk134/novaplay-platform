package com.novaplay.module.studio.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.studio.api.event.StudioEventTopics;
import com.novaplay.module.studio.domain.event.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class StudioEventRelay {

    private final ObjectProvider<MqPublisher> mqPublisherProvider;

    @EventListener
    public void on(StudioCreatedEvent e) { relay(StudioEventTopics.CREATED, e); }
    @EventListener
    public void on(StudioApprovedEvent e) { relay(StudioEventTopics.APPROVED, e); }
    @EventListener
    public void on(StudioRejectedEvent e) { relay(StudioEventTopics.REJECTED, e); }
    @EventListener
    public void on(StudioEnabledEvent e) { relay(StudioEventTopics.ENABLED, e); }
    @EventListener
    public void on(StudioDisabledEvent e) { relay(StudioEventTopics.DISABLED, e); }
    @EventListener
    public void on(StudioMemberJoinedEvent e) { relay(StudioEventTopics.MEMBER_JOINED, e); }
    @EventListener
    public void on(StudioMemberQuitEvent e) { relay(StudioEventTopics.MEMBER_QUIT, e); }
    @EventListener
    public void on(StudioLeaderChangedEvent e) { relay(StudioEventTopics.LEADER_CHANGED, e); }
    @EventListener
    public void on(StudioNoticeChangedEvent e) { relay(StudioEventTopics.NOTICE_CHANGED, e); }
    @EventListener
    public void on(StudioProfileChangedEvent e) { relay(StudioEventTopics.PROFILE_CHANGED, e); }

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
