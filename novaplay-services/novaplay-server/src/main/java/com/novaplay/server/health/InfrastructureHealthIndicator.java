package com.novaplay.server.health;

import com.novaplay.common.ai.AiGatewayService;
import com.novaplay.common.cache.CacheService;
import com.novaplay.common.file.FileStorageService;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.common.openapi.OpenApiGatewayService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Infrastructure connectivity health indicator.
 */
@Component
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class InfrastructureHealthIndicator implements HealthIndicator {

    private final DataSource dataSource;
    private final ObjectProvider<RedisConnectionFactory> redisConnectionFactory;
    private final ObjectProvider<org.springframework.amqp.rabbit.core.RabbitTemplate> rabbitTemplate;
    private final ObjectProvider<CacheService> cacheService;
    private final ObjectProvider<MqPublisher> mqPublisher;
    private final ObjectProvider<FileStorageService> fileStorageService;
    private final ObjectProvider<AiGatewayService> aiGatewayService;

    @Override
    public Health health() {
        Map<String, Object> details = new LinkedHashMap<>();
        boolean allUp = true;

        allUp &= checkMySql(details);
        allUp &= checkRedis(details);
        allUp &= checkRabbitMq(details);
        allUp &= checkMinio(details);
        checkBeans(details);

        Health.Builder builder = allUp ? Health.up() : Health.down();
        return builder.withDetails(details).build();
    }

    private boolean checkMySql(Map<String, Object> details) {
        try {
            new JdbcTemplate(dataSource).queryForObject("SELECT 1", Integer.class);
            details.put("mysql", "UP");
            return true;
        } catch (Exception e) {
            details.put("mysql", "DOWN: " + e.getMessage());
            return false;
        }
    }

    private boolean checkRedis(Map<String, Object> details) {
        RedisConnectionFactory factory = redisConnectionFactory.getIfAvailable();
        if (factory == null) {
            details.put("redis", "SKIPPED");
            return true;
        }
        try {
            factory.getConnection().ping();
            details.put("redis", "UP");
            return true;
        } catch (Exception e) {
            details.put("redis", "DOWN: " + e.getMessage());
            return false;
        }
    }

    private boolean checkRabbitMq(Map<String, Object> details) {
        var template = rabbitTemplate.getIfAvailable();
        if (template == null) {
            details.put("rabbitmq", "SKIPPED");
            return true;
        }
        try (var connection = template.getConnectionFactory().createConnection()) {
            details.put("rabbitmq", connection.isOpen() ? "UP" : "DOWN");
            return connection.isOpen();
        } catch (Exception e) {
            details.put("rabbitmq", "DOWN: " + e.getMessage());
            return false;
        }
    }

    private boolean checkMinio(Map<String, Object> details) {
        FileStorageService storage = fileStorageService.getIfAvailable();
        if (storage == null) {
            details.put("minio", "SKIPPED");
            return true;
        }
        try {
            storage.getPresignedUrl("novaplay", ".health-check", java.time.Duration.ofMinutes(1));
            details.put("minio", "UP");
            return true;
        } catch (Exception e) {
            details.put("minio", "DOWN: " + e.getMessage());
            return false;
        }
    }

    private void checkBeans(Map<String, Object> details) {
        cacheService.ifAvailable(s -> details.put("cacheService", s.getClass().getSimpleName()));
        mqPublisher.ifAvailable(p -> details.put("mqPublisher", p.getClass().getSimpleName()));
        aiGatewayService.ifAvailable(a -> details.put("aiGateway", a.getClass().getSimpleName()));
        details.put("openApiGateway", OpenApiGatewayService.class.getSimpleName() + " (interface)");
    }
}
