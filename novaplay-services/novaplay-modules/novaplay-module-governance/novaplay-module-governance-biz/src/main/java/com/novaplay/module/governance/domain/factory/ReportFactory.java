package com.novaplay.module.governance.domain.factory;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.governance.domain.enums.ReportErrorCode;
import com.novaplay.module.governance.domain.enums.ReportStatus;
import com.novaplay.module.governance.domain.enums.ReportTargetType;
import com.novaplay.module.governance.domain.enums.ReportType;
import com.novaplay.module.governance.domain.model.Evidence;
import com.novaplay.module.governance.domain.model.Report;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class ReportFactory {

    private ReportFactory() {
    }

    public static Report create(Long reporterId, String targetType, Long targetId,
                                String reportType, String reason, List<Long> evidenceFileIds,
                                LocalDateTime now) {
        ReportTargetType type = resolveTargetType(targetType);
        ReportType rType = resolveReportType(reportType);
        List<Evidence> evidences = new ArrayList<>();
        if (evidenceFileIds != null) {
            int order = 0;
            for (Long fileId : evidenceFileIds) {
                evidences.add(Evidence.builder().ossFileId(fileId).sortOrder(order++).build());
            }
        }
        return Report.builder()
                .reporterId(reporterId)
                .targetType(type)
                .targetId(targetId)
                .reportType(rType)
                .reason(reason)
                .status(ReportStatus.PENDING)
                .evidences(evidences)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    private static ReportTargetType resolveTargetType(String targetType) {
        try {
            ReportTargetType type = ReportTargetType.from(targetType);
            if (!type.isEnabled()) {
                throw new BusinessException(ReportErrorCode.GOV_REPORT_TARGET_TYPE_INVALID);
            }
            return type;
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ReportErrorCode.GOV_REPORT_TARGET_TYPE_INVALID);
        }
    }

    private static ReportType resolveReportType(String reportType) {
        try {
            return ReportType.from(reportType);
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ReportErrorCode.GOV_REPORT_TYPE_INVALID);
        }
    }
}
