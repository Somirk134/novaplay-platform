package com.novaplay.module.marketing.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class TaskCompletedDomainEvent extends AbstractDomainEvent {
    private final Long userId;
    private final Long taskId;
    private final Long taskRecordId;

    public TaskCompletedDomainEvent(Long userId, Long taskId, Long taskRecordId) {
        this.userId = userId;
        this.taskId = taskId;
        this.taskRecordId = taskRecordId;
    }

    @Override public String getAggregateId() { return String.valueOf(taskRecordId); }
    @Override public String getAggregateType() { return "TaskRecord"; }
}
