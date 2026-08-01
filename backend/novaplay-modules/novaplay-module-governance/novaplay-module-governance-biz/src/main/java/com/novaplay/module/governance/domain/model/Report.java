package com.novaplay.module.governance.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.governance.domain.enums.ReportErrorCode;
import com.novaplay.module.governance.domain.enums.ReportResult;
import com.novaplay.module.governance.domain.enums.ReportStatus;
import com.novaplay.module.governance.domain.enums.ReportTargetType;
import com.novaplay.module.governance.domain.enums.ReportType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Report {
    @Builder.Default
    private List<Evidence> evidences = new ArrayList<>();
    private Long id;
    private Long reporterId;
    private ReportTargetType targetType;
    private Long targetId;
    private ReportType reportType;
    private String reason;
    private ReportStatus status;
    private ReportResult result;
    private LocalDateTime closedAt;
    private Long operatorId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public void assignId(Long id) {
        this.id = id;
    }

    public void cancel(Long reporterId, LocalDateTime now) {
        if (status == ReportStatus.CLOSED && result == ReportResult.CANCELLED) {
            return;
        }
        if (status != ReportStatus.PENDING || !Objects.equals(this.reporterId, reporterId)) {
            throw new BusinessException(ReportErrorCode.GOV_REPORT_CANCEL_FORBIDDEN);
        }
        status = ReportStatus.CLOSED;
        result = ReportResult.CANCELLED;
        closedAt = now;
        updatedAt = now;
    }

    public void moveToInReview(LocalDateTime now) {
        if (status != ReportStatus.PENDING) {
            throw new BusinessException(ReportErrorCode.GOV_REPORT_STATUS_INVALID);
        }
        status = ReportStatus.IN_REVIEW;
        updatedAt = now;
    }

    public void close(ReportResult closeResult, Long operatorId, LocalDateTime now) {
        if (status == ReportStatus.CLOSED) {
            throw new BusinessException(ReportErrorCode.GOV_REPORT_STATUS_INVALID);
        }
        if (closeResult == ReportResult.CANCELLED) {
            throw new BusinessException(ReportErrorCode.GOV_REPORT_STATUS_INVALID);
        }
        status = ReportStatus.CLOSED;
        result = closeResult;
        this.operatorId = operatorId;
        closedAt = now;
        updatedAt = now;
    }

    public boolean isActive() {
        return status == ReportStatus.PENDING || status == ReportStatus.IN_REVIEW;
    }

    public List<Long> evidenceFileIds() {
        return evidences.stream().map(Evidence::getOssFileId).toList();
    }
}
