package com.novaplay.module.studio.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.studio.domain.enums.ApplyStatus;
import com.novaplay.module.studio.domain.enums.StudioErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class StudioApply {

    private Long id;
    private Long userId;
    private Long studioId;
    private String applyNo;
    private String applyReason;
    private String studioName;
    private ApplyStatus status;
    private Long auditTaskId;
    private String rejectReason;
    private LocalDateTime approvedAt;
    private LocalDateTime rejectedAt;

    public static StudioApply submit(Long userId, String applyNo, String studioName, String reason) {
        return StudioApply.builder()
                .userId(userId)
                .applyNo(applyNo)
                .studioName(studioName)
                .applyReason(reason)
                .status(ApplyStatus.PENDING)
                .build();
    }

    public void assertPending() {
        if (status != ApplyStatus.PENDING) {
            throw new BusinessException(StudioErrorCode.APPLY_NOT_PENDING);
        }
    }

    public void approve(Long studioId, LocalDateTime at) {
        assertPending();
        this.status = ApplyStatus.APPROVED;
        this.studioId = studioId;
        this.approvedAt = at;
        this.rejectReason = null;
    }

    public void reject(String reason, LocalDateTime at) {
        assertPending();
        this.status = ApplyStatus.REJECTED;
        this.rejectReason = reason;
        this.rejectedAt = at;
    }

    public void cancel() {
        assertPending();
        this.status = ApplyStatus.CANCELLED;
    }

    public boolean isPending() {
        return status == ApplyStatus.PENDING;
    }
}
