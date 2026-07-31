package com.novaplay.common.event;

/**
 * In-process domain event publisher contract.
 *
 * <p>The default implementation delegates to Spring's
 * {@code ApplicationEventPublisher}; listeners subscribe with
 * {@code @EventListener} (synchronous) or {@code @Async @EventListener}
 * (asynchronous, on the unified event executor).
 */
public interface DomainEventPublisher {

    void publish(DomainEvent event);
}
