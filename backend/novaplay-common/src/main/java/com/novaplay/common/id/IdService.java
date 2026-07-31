package com.novaplay.common.id;

/**
 * Unified distributed ID generation contract.
 *
 * <p>Exposed as a Spring bean so infrastructure layers (MyBatis Plus
 * identifier generator, event IDs, business codes) all share one
 * consistent Snowflake instance.
 */
public interface IdService {

    long nextId();

    String nextIdStr();
}
