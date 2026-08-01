package com.novaplay.module.marketing.domain.factory;

import com.novaplay.module.marketing.domain.enums.RewardType;
import com.novaplay.module.marketing.domain.model.Task;
import com.novaplay.module.marketing.domain.model.TaskRecord;

public final class TaskFactory {

    private TaskFactory() {
    }

    public static Task create(String taskCode, String taskName, String taskType, int targetValue,
                            String rewardType, String rewardValue) {
        return Task.create(taskCode, taskName, taskType, targetValue,
                RewardType.from(rewardType), rewardValue);
    }

    public static TaskRecord startRecord(Long userId, Long taskId) {
        return TaskRecord.start(userId, taskId);
    }
}
