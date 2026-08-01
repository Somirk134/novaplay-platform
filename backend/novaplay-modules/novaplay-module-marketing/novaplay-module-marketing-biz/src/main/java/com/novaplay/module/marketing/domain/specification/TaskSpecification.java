package com.novaplay.module.marketing.domain.specification;

import com.novaplay.module.marketing.domain.enums.TaskRecordStatus;
import com.novaplay.module.marketing.domain.enums.TaskStatus;
import com.novaplay.module.marketing.domain.model.Task;
import com.novaplay.module.marketing.domain.model.TaskRecord;

import java.time.LocalDateTime;

public final class TaskSpecification {

    private TaskSpecification() {
    }

    public static boolean isCompletable(Task task, TaskRecord record, LocalDateTime now) {
        if (task == null || record == null) {
            return false;
        }
        if (task.getStatus() != TaskStatus.ONLINE || !task.isActive(now)) {
            return false;
        }
        return record.getStatus() == TaskRecordStatus.IN_PROGRESS
                && record.getProgress() >= task.getTargetValue();
    }

    public static boolean canReward(TaskRecord record) {
        return record != null && record.getStatus() == TaskRecordStatus.COMPLETED;
    }

    public static boolean isInProgress(TaskRecord record) {
        return record != null && record.getStatus() == TaskRecordStatus.IN_PROGRESS;
    }
}
