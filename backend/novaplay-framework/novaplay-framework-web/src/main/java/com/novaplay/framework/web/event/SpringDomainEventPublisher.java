package com.novaplay.framework.web.event;

import com.novaplay.common.event.DomainEvent;
import com.novaplay.common.event.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;

/**
 * Spring-based in-process domain event publisher.
 */
@Slf4j
@RequiredArgsConstructor
public class SpringDomainEventPublisher implements DomainEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void publish(DomainEvent event) {
        log.debug("Publishing domain event: type={}, eventId={}, aggregate={}#{}",
                event.getEventType(), event.getEventId(), event.getAggregateType(), event.getAggregateId());
        applicationEventPublisher.publishEvent(event);
    }
}
