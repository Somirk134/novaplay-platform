package com.novaplay.module.marketing.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.marketing.api.dto.CompleteTaskRequest;
import com.novaplay.module.marketing.api.dto.CreateTaskRequest;
import com.novaplay.module.marketing.api.dto.GrantRewardRequest;
import com.novaplay.module.marketing.api.dto.ProgressTaskRequest;
import com.novaplay.module.marketing.api.dto.TaskProgressDTO;
import com.novaplay.module.marketing.api.dto.UpdateTaskRequest;
import com.novaplay.module.marketing.api.event.MarketingEventTopics;
import com.novaplay.module.marketing.application.assembler.MarketingAssembler;
import com.novaplay.module.marketing.domain.enums.TaskStatus;
import com.novaplay.module.marketing.domain.enums.StatisticsDimension;
import com.novaplay.module.marketing.domain.event.TaskCompletedDomainEvent;
import com.novaplay.module.marketing.domain.factory.TaskFactory;
import com.novaplay.module.marketing.domain.gateway.MarketingCacheGateway;
import com.novaplay.module.marketing.domain.model.Task;
import com.novaplay.module.marketing.domain.model.TaskRecord;
import com.novaplay.module.marketing.domain.repository.TaskRecordRepository;
import com.novaplay.module.marketing.domain.repository.TaskRepository;
import com.novaplay.module.marketing.domain.service.TaskDomainService;
import com.novaplay.module.marketing.domain.specification.TaskSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class TaskApplicationService {
    private static final String AGGREGATE_TASK = "Task";
    private static final String AGGREGATE_TASK_RECORD = "TaskRecord";

    private final TaskRepository taskRepository;
    private final TaskRecordRepository taskRecordRepository;
    private final TaskDomainService taskDomainService;
    private final @Lazy RewardApplicationService rewardApplicationService;
    private final MarketingCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;
    private final DomainEventPublisher eventPublisher;
    private final StatisticsProjectionService statisticsProjectionService;

    @Transactional(rollbackFor = Exception.class)
    public Long create(CreateTaskRequest request) {
        Task task = TaskFactory.create(request.getTaskCode(), request.getTaskName(), request.getTaskType(),
                request.getTargetValue() == null ? 1 : request.getTargetValue(),
                request.getRewardType(), request.getRewardValue());
        task.update(request.getTaskName(), request.getTargetValue() == null ? 1 : request.getTargetValue(),
                null, request.getRewardValue(), request.getStartAt(), request.getEndAt(), request.getDailyLimit());
        task = taskRepository.save(task);
        cacheGateway.evictTask(task.getId());
        return task.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(UpdateTaskRequest request) {
        Task task = taskDomainService.requireTask(request.getId());
        if (request.getTaskName() != null || request.getRewardValue() != null) {
            task.update(request.getTaskName(), task.getTargetValue(), task.getRewardType(),
                    request.getRewardValue(), task.getStartAt(), task.getEndAt(), task.getDailyLimit());
        }
        if (request.getStatus() != null) {
            TaskStatus status = TaskStatus.valueOf(request.getStatus());
            if (status == TaskStatus.ONLINE) task.online();
            else if (status == TaskStatus.OFFLINE) task.offline();
        }
        taskRepository.update(task);
        cacheGateway.evictTask(task.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void initUserTasks(Long userId, String taskType) {
        taskRepository.findByTypeAndStatus(taskType, TaskStatus.ONLINE.name(), 0, 50).forEach(task -> {
            if (taskDomainService.findRecord(userId, task.getId()).isEmpty()) {
                taskRecordRepository.save(TaskFactory.startRecord(userId, task.getId()));
                statisticsProjectionService.increment(StatisticsDimension.TASK, String.valueOf(task.getId()), "participation", 1);
            }
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public TaskProgressDTO progress(ProgressTaskRequest request) {
        LocalDateTime now = LocalDateTime.now();
        Task task = taskDomainService.requireTask(request.getTaskId());
        TaskRecord record = taskDomainService.findRecord(request.getUserId(), request.getTaskId())
                .orElseGet(() -> taskRecordRepository.save(TaskFactory.startRecord(request.getUserId(), task.getId())));
        int delta = request.getIncrement() == null ? 1 : request.getIncrement();
        record.progress(delta, task.getTargetValue());
        taskRecordRepository.update(record);
        cacheGateway.evictTaskRecords(request.getUserId());
        if (TaskSpecification.isCompletable(task, record, now)) {
            completeInternal(task, record, now);
        }
        return MarketingAssembler.toTaskProgressDTO(record, task);
    }

    @Transactional(rollbackFor = Exception.class)
    public void complete(CompleteTaskRequest request) {
        LocalDateTime now = LocalDateTime.now();
        Task task = taskDomainService.requireTask(request.getTaskId());
        TaskRecord record = taskDomainService.findRecord(request.getUserId(), request.getTaskId())
                .orElseGet(() -> taskRecordRepository.save(TaskFactory.startRecord(request.getUserId(), task.getId())));
        record.complete(now);
        taskRecordRepository.update(record);
        completeInternal(task, record, now);
    }

    @Transactional(rollbackFor = Exception.class)
    public void reward(Long userId, Long taskId) {
        LocalDateTime now = LocalDateTime.now();
        Task task = taskDomainService.requireTask(taskId);
        TaskRecord record = taskDomainService.findRecord(userId, taskId).orElseThrow();
        if (!TaskSpecification.canReward(record)) return;
        record.reward(now);
        taskRecordRepository.update(record);
        dispatchTaskReward(task, record, now);
        cacheGateway.evictTaskRecords(userId);
    }

    private void completeInternal(Task task, TaskRecord record, LocalDateTime now) {
        if (record.getCompletedAt() == null) {
            record.complete(now);
            taskRecordRepository.update(record);
        }
        eventPublisher.publish(new TaskCompletedDomainEvent(record.getUserId(), task.getId(), record.getId()));
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", record.getUserId());
        payload.put("taskId", task.getId());
        payload.put("timestamp", now);
        outboxService.enqueue("TaskCompleted", MarketingEventTopics.TASK_COMPLETED,
                AGGREGATE_TASK_RECORD, String.valueOf(record.getId()), payload);
        statisticsProjectionService.increment(StatisticsDimension.TASK, String.valueOf(task.getId()), "completed", 1);
        if (TaskSpecification.canReward(record)) {
            record.reward(now);
            taskRecordRepository.update(record);
            dispatchTaskReward(task, record, now);
        }
        cacheGateway.evictTaskRecords(record.getUserId());
    }

    private void dispatchTaskReward(Task task, TaskRecord record, LocalDateTime now) {
        GrantRewardRequest reward = new GrantRewardRequest();
        reward.setUserId(record.getUserId());
        reward.setRewardType(task.getRewardType().name());
        reward.setRewardSource("TASK");
        reward.setSourceId(String.valueOf(task.getId()));
        reward.setIdempotentKey("task-reward:" + record.getUserId() + ":" + task.getId());
        rewardApplicationService.grant(reward);
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", record.getUserId());
        payload.put("taskId", task.getId());
        payload.put("rewardType", task.getRewardType().name());
        payload.put("timestamp", now);
        outboxService.enqueue("TaskRewarded", MarketingEventTopics.TASK_REWARDED,
                AGGREGATE_TASK, String.valueOf(task.getId()), payload);
        statisticsProjectionService.increment(StatisticsDimension.TASK, String.valueOf(task.getId()), "rewarded", 1);
    }
}
