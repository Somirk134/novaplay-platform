package com.novaplay.framework.es.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.List;

/**
 * Elasticsearch configuration properties.
 */
@Data
@ConfigurationProperties(prefix = "novaplay.es")
public class EsProperties {

    private boolean enabled = true;
    private List<String> hosts = List.of("localhost:9200");
    private String username;
    private String password;
    private Duration connectTimeout = Duration.ofSeconds(5);
    private int bulkSize = 500;
    private Duration bulkFlushInterval = Duration.ofSeconds(5);
}
