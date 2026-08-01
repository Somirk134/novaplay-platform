package com.novaplay.module.user.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.user.domain.enums.RealNameStatus;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import com.novaplay.module.user.domain.model.vo.IdCardNo;
import com.novaplay.module.user.domain.model.vo.RealName;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Real-name verification apply aggregate (user_real_name_apply, 003
 * §5.2). Business flow only - back-office audit UI ships with the admin
 * phase; approve/reject transitions are triggered by the audit result.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RealNameApply {

    private Long id;
    private Long userId;
    private RealName realName;
    private IdCardNo idCard;
    private String faceVerifyId;
    private String faceVerifyResult;
    private RealNameStatus status;
    private Long auditTaskId;
    private String rejectReason;
    private LocalDateTime approvedAt;

    /**
     * Submit a new apply; every apply starts PENDING.
     */
    public static RealNameApply submit(Long userId, RealName realName, IdCardNo idCard) {
        return RealNameApply.builder()
                .userId(userId)
                .realName(realName)
                .idCard(idCard)
                .status(RealNameStatus.PENDING)
                .build();
    }

    public void assertPending() {
        if (status != RealNameStatus.PENDING) {
            throw new BusinessException(UserErrorCode.REAL_NAME_APPLY_NOT_PENDING);
        }
    }

    public void approve(LocalDateTime at) {
        assertPending();
        this.status = RealNameStatus.APPROVED;
        this.approvedAt = at;
        this.rejectReason = null;
    }

    public void reject(String reason) {
        assertPending();
        this.status = RealNameStatus.REJECTED;
        this.rejectReason = reason;
    }

    public boolean isPending() {
        return status == RealNameStatus.PENDING;
    }
}
