package com.novaplay.module.governance.infrastructure.cache;

import com.novaplay.module.governance.api.dto.ReportDetailDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportCacheGatewayImplTest {
    @Mock ObjectProvider<StringRedisTemplate> redisProvider;
    @Mock StringRedisTemplate redis;
    @Mock ValueOperations<String, String> ops;
    ReportCacheGatewayImpl gateway;

    @BeforeEach void init() {
        gateway = new ReportCacheGatewayImpl(redisProvider);
    }

    @Test void noRedis() {
        when(redisProvider.getIfAvailable()).thenReturn(null);
        gateway.evictDetail(1L);
        gateway.evictPending("POST", 1L);
        gateway.evictReviewPending(1L);
        gateway.putDetail(new ReportDetailDTO());
        assertTrue(gateway.getDetail(1L).isEmpty());
    }

    @Test void withRedis() {
        when(redisProvider.getIfAvailable()).thenReturn(redis);
        when(redis.opsForValue()).thenReturn(ops);
        ReportDetailDTO dto = new ReportDetailDTO(); dto.setReportId(1L);
        gateway.putDetail(dto);
        verify(ops).set(eq("gov:report:1"), anyString(), any(Duration.class));
        when(ops.get("gov:report:1")).thenReturn("{\"reportId\":1}");
        Optional<ReportDetailDTO> got = gateway.getDetail(1L);
        assertTrue(got.isPresent());
        when(ops.get("gov:report:2")).thenReturn(null);
        assertTrue(gateway.getDetail(2L).isEmpty());
        when(ops.get("gov:report:3")).thenReturn(" ");
        assertTrue(gateway.getDetail(3L).isEmpty());
        gateway.evictDetail(1L);
        gateway.evictPending("POST", 1L);
        gateway.evictReviewPending(9L);
        verify(redis).delete("gov:report:1");
        verify(redis).delete("gov:report:pending:POST:1");
        verify(redis).delete("review:report:pending:9");
    }
}
