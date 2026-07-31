package com.novaplay.framework.oss.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * MinIO configuration properties.
 */
@Data
@ConfigurationProperties(prefix = "novaplay.minio")
public class MinioProperties {

    private boolean enabled = true;
    private String endpoint = "http://localhost:9000";
    private String accessKey = "minioadmin";
    private String secretKey = "minioadmin";
    private String defaultBucket = "novaplay";
}
