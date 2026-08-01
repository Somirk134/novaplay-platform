package com.novaplay.module.governance.domain.gateway;

import com.novaplay.module.governance.api.dto.ReportDetailDTO;

import java.util.Optional;

public interface ReportCacheGateway {
    void evictDetail(Long reportId);
    void evictPending(String targetType, Long targetId);
    void evictReviewPending(Long reviewId);
    void putDetail(ReportDetailDTO detail);
    Optional<ReportDetailDTO> getDetail(Long reportId);
}
