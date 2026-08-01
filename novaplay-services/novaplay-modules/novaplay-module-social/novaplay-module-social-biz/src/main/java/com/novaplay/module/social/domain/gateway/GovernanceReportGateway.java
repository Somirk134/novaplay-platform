package com.novaplay.module.social.domain.gateway;

import java.util.List;

/**
 * Cross-context gateway to Governance report capability.
 * Social must not persist social_report; target_type=POST/COMMENT.
 */
public interface GovernanceReportGateway {
    Long report(String targetType, Long targetId, Long reporterId, String reportType, List<Long> evidenceOssFileIds);
}
