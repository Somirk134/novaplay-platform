package com.novaplay.framework.web.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Snowflake ID generator properties.
 *
 * <p>Each deployed instance must be assigned a unique
 * workerId/datacenterId pair (0-31 each).
 */
@Data
@ConfigurationProperties(prefix = "novaplay.id")
public class IdProperties {

    /**
     * Snowflake worker id (0-31).
     */
    private long workerId = 1;

    /**
     * Snowflake datacenter id (0-31).
     */
    private long datacenterId = 1;
}
