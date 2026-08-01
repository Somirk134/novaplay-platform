package com.novaplay.module.governance.domain.specification;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.governance.domain.enums.ReportErrorCode;
import com.novaplay.module.governance.domain.model.Report;

import java.util.Optional;

public final class ReportSpecification {

    private ReportSpecification() {
    }

    public static void assertNoActiveReport(Optional<Report> existing) {
        if (existing.isPresent() && existing.get().isActive()) {
            throw new BusinessException(ReportErrorCode.GOV_REPORT_DUPLICATE);
        }
    }

    public static boolean canCancel(Report report, Long reporterId) {
        return report.getStatus().name().equals("PENDING")
                && report.getReporterId().equals(reporterId);
    }
}
