package com.novaplay.module.marketing.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import com.novaplay.module.marketing.domain.enums.TaskRecordStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class TaskRecord {
    private Long id;
    private Long userId;
    private Long taskId;
    private int progress;
    private TaskRecordStatus status;
    private LocalDateTime completedAt;
    private LocalDateTime rewardedAt;

    public static TaskRecord start(Long userId, Long taskId) {
        return TaskRecord.builder()
                .userId(userId)
                .taskId(taskId)
                .progress(0)
                .status(TaskRecordStatus.IN_PROGRESS)
                .build();
    }

    public void progress(int delta, int targetValue) {
        if (status != TaskRecordStatus.IN_PROGRESS) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        progress = Math.min(targetValue, progress + delta);
        if (progress >= targetValue) {
            status = TaskRecordStatus.COMPLETED;
        }
    }

    public void complete(LocalDateTime now) {
        if (status != TaskRecordStatus.IN_PROGRESS && status != TaskRecordStatus.COMPLETED) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        status = TaskRecordStatus.COMPLETED;
        completedAt = now;
    }

    public void reward(LocalDateTime now) {
        if (status == TaskRecordStatus.REWARDED) {
            throw new BusinessException(MarketingErrorCode.TASK_ALREADY_REWARDED);
        }
        if (status != TaskRecordStatus.COMPLETED) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        status = TaskRecordStatus.REWARDED;
        rewardedAt = now;
    }

    public void expire() {
        if (status == TaskRecordStatus.REWARDED) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        status = TaskRecordStatus.EXPIRED;
    }
}
