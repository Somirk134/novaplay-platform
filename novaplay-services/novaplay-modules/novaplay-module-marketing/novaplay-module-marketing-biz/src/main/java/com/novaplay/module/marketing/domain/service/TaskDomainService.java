package com.novaplay.module.marketing.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import com.novaplay.module.marketing.domain.model.Task;
import com.novaplay.module.marketing.domain.model.TaskRecord;
import com.novaplay.module.marketing.domain.repository.TaskRecordRepository;
import com.novaplay.module.marketing.domain.repository.TaskRepository;

import java.util.Optional;

public class TaskDomainService {
    private final TaskRepository taskRepository;
    private final TaskRecordRepository taskRecordRepository;

    public TaskDomainService(TaskRepository taskRepository, TaskRecordRepository taskRecordRepository) {
        this.taskRepository = taskRepository;
        this.taskRecordRepository = taskRecordRepository;
    }

    public Task requireTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new BusinessException(MarketingErrorCode.TASK_NOT_FOUND));
    }

    public Task requireTaskByCode(String taskCode) {
        return taskRepository.findByCode(taskCode)
                .orElseThrow(() -> new BusinessException(MarketingErrorCode.TASK_NOT_FOUND));
    }

    public TaskRecord requireRecord(Long id) {
        return taskRecordRepository.findById(id)
                .orElseThrow(() -> new BusinessException(MarketingErrorCode.TASK_NOT_FOUND));
    }

    public Optional<TaskRecord> findRecord(Long userId, Long taskId) {
        return taskRecordRepository.findByUserAndTask(userId, taskId);
    }
}
