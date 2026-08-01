package com.novaplay.module.social.infrastructure.gateway;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import com.novaplay.module.social.domain.gateway.GovernanceReportGateway;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * Governance Frozen PL currently exposes ReviewReportApi(reviewId only).
 * POST/COMMENT report requires Governance PL extension — non-blocking Design Gap.
 */
@Slf4j
@Component
@Profile("!standalone")
public class GovernanceReportGatewayImpl implements GovernanceReportGateway {
    @Override
    public Long report(String targetType, Long targetId, Long reporterId, String reportType, List<Long> evidenceOssFileIds) {
        log.warn("Governance report for targetType={} targetId={} unavailable via frozen ReviewReportApi", targetType, targetId);
        throw new BusinessException(SocialErrorCode.GOVERNANCE_REPORT_UNAVAILABLE);
    }
}
