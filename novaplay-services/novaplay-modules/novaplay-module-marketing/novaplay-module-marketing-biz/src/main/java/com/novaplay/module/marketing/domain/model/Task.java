package com.novaplay.module.marketing.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import com.novaplay.module.marketing.domain.enums.RewardType;
import com.novaplay.module.marketing.domain.enums.TaskStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Task {
    private Long id;
    private String taskCode;
    private String taskName;
    private String taskType;
    private int targetValue;
    private RewardType rewardType;
    private String rewardValue;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private TaskStatus status;
    private Integer dailyLimit;

    public static Task create(String taskCode, String taskName, String taskType, int targetValue,
                              RewardType rewardType, String rewardValue) {
        return Task.builder()
                .taskCode(taskCode)
                .taskName(taskName)
                .taskType(taskType)
                .targetValue(targetValue <= 0 ? 1 : targetValue)
                .rewardType(rewardType)
                .rewardValue(rewardValue)
                .status(TaskStatus.DRAFT)
                .build();
    }

    public void online() {
        if (status != TaskStatus.DRAFT && status != TaskStatus.OFFLINE) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        status = TaskStatus.ONLINE;
    }

    public void offline() {
        if (status != TaskStatus.ONLINE) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        status = TaskStatus.OFFLINE;
    }

    public void update(String taskName, int targetValue, RewardType rewardType, String rewardValue,
                       LocalDateTime startAt, LocalDateTime endAt, Integer dailyLimit) {
        if (taskName != null) this.taskName = taskName;
        this.targetValue = targetValue <= 0 ? 1 : targetValue;
        if (rewardType != null) this.rewardType = rewardType;
        if (rewardValue != null) this.rewardValue = rewardValue;
        this.startAt = startAt;
        this.endAt = endAt;
        this.dailyLimit = dailyLimit;
    }

    public boolean isActive(LocalDateTime now) {
        if (status != TaskStatus.ONLINE) {
            return false;
        }
        if (startAt != null && now.isBefore(startAt)) {
            return false;
        }
        return endAt == null || !now.isAfter(endAt);
    }
}
