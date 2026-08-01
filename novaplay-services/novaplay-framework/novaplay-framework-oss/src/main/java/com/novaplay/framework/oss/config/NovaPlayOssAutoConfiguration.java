package com.novaplay.framework.oss.config;

import com.novaplay.common.file.FileStorageService;
import com.novaplay.framework.oss.properties.MinioProperties;
import com.novaplay.framework.oss.service.MinioFileStorageService;
import io.minio.MinioClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * MinIO auto configuration.
 */
@AutoConfiguration
@EnableConfigurationProperties(MinioProperties.class)
@ConditionalOnProperty(prefix = "novaplay.minio", name = "enabled", havingValue = "true", matchIfMissing = true)
public class NovaPlayOssAutoConfiguration {

    @Bean
    public MinioClient minioClient(MinioProperties properties) {
        return MinioClient.builder()
                .endpoint(properties.getEndpoint())
                .credentials(properties.getAccessKey(), properties.getSecretKey())
                .build();
    }

    @Bean
    public FileStorageService fileStorageService(MinioClient minioClient, MinioProperties properties) {
        return new MinioFileStorageService(minioClient, properties);
    }
}
