package com.novaplay.module.governance.infrastructure.cache;

import cn.hutool.json.JSONUtil;
import com.novaplay.module.governance.api.dto.ReportDetailDTO;
import com.novaplay.module.governance.domain.gateway.ReportCacheGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@Component
@Profile("!standalone")
@RequiredArgsConstructor
public class ReportCacheGatewayImpl implements ReportCacheGateway {

    private static final Duration DETAIL_TTL = Duration.ofMinutes(15);
    private static final Duration PENDING_TTL = Duration.ofHours(24);

    private final ObjectProvider<StringRedisTemplate> redisProvider;

    @Override
    public void evictDetail(Long reportId) {
        redis().ifPresent(r -> r.delete(detailKey(reportId)));
    }

    @Override
    public void evictPending(String targetType, Long targetId) {
        redis().ifPresent(r -> r.delete(pendingKey(targetType, targetId)));
    }

    @Override
    public void evictReviewPending(Long reviewId) {
        redis().ifPresent(r -> r.delete("review:report:pending:" + reviewId));
    }

    @Override
    public void putDetail(ReportDetailDTO detail) {
        redis().ifPresent(r -> r.opsForValue().set(detailKey(detail.getReportId()),
                JSONUtil.toJsonStr(detail), DETAIL_TTL));
    }

    @Override
    public Optional<ReportDetailDTO> getDetail(Long reportId) {
        return redis().flatMap(r -> {
            String json = r.opsForValue().get(detailKey(reportId));
            if (json == null || json.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(JSONUtil.toBean(json, ReportDetailDTO.class));
        });
    }

    private Optional<StringRedisTemplate> redis() {
        return Optional.ofNullable(redisProvider.getIfAvailable());
    }

    private static String detailKey(Long reportId) {
        return "gov:report:" + reportId;
    }

    private static String pendingKey(String targetType, Long targetId) {
        return "gov:report:pending:" + targetType + ":" + targetId;
    }
}
