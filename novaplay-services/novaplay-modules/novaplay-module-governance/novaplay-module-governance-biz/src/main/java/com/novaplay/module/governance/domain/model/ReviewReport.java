package com.novaplay.module.governance.domain.model;

import com.novaplay.module.governance.domain.enums.ReportStatus;
import com.novaplay.module.governance.domain.enums.ReportTargetType;
import com.novaplay.module.governance.domain.enums.ReportType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ReviewReport {
    @Builder.Default
    private List<ReportEvidence> evidences = new ArrayList<>();
    private Long id;
    private Long reporterId;
    private ReportTargetType targetType;
    private Long targetId;
    private ReportType reportType;
    private ReportStatus status;

    public static ReviewReport create(Long reporterId, Long reviewId, ReportType reportType,
                                      List<Long> ossFileIds) {
        List<ReportEvidence> evidences = new ArrayList<>();
        if (ossFileIds != null) {
            for (Long ossId : ossFileIds) {
                evidences.add(ReportEvidence.builder().ossFileId(ossId).build());
            }
        }
        return ReviewReport.builder()
                .reporterId(reporterId)
                .targetType(ReportTargetType.REVIEW)
                .targetId(reviewId)
                .reportType(reportType)
                .status(ReportStatus.PENDING)
                .evidences(evidences)
                .build();
    }
}
