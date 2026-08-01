package com.novaplay.module.user.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.user.domain.enums.DeactivateStatus;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Account deactivation apply aggregate (user_deactivate_apply, 003 §5.2).
 * Submitting starts a 7-day cooling period; the apply can be cancelled
 * until the period ends, after which completion deactivates the user.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class DeactivateApply {

    public static final int COOLING_DAYS = 7;

    private Long id;
    private Long userId;
    private DeactivateStatus status;
    private String reason;
    private LocalDateTime coolingEndAt;
    /** 注销时间 */
    private LocalDateTime completedAt;

    public static DeactivateApply submit(Long userId, String reason, LocalDateTime now) {
        return DeactivateApply.builder()
                .userId(userId)
                .status(DeactivateStatus.COOLING)
                .reason(reason)
                .coolingEndAt(now.plusDays(COOLING_DAYS))
                .build();
    }

    public boolean isOngoing() {
        return status == DeactivateStatus.PENDING || status == DeactivateStatus.COOLING;
    }

    public void cancel() {
        if (!isOngoing()) {
            throw new BusinessException(UserErrorCode.DEACTIVATE_APPLY_NOT_CANCELABLE);
        }
        this.status = DeactivateStatus.CANCELLED;
    }

    public void complete(LocalDateTime now) {
        if (!isOngoing()) {
            throw new BusinessException(UserErrorCode.DEACTIVATE_APPLY_NOT_CANCELABLE);
        }
        if (coolingEndAt != null && now.isBefore(coolingEndAt)) {
            throw new BusinessException(UserErrorCode.DEACTIVATE_COOLING_NOT_ENDED);
        }
        this.status = DeactivateStatus.COMPLETED;
        this.completedAt = now;
    }
}
