package com.novaplay.common.event;

/**
 * Domain event marker interface.
 */
public interface DomainEvent extends Event {

    String getAggregateId();

    String getAggregateType();
}
