package com.novaplay.module.marketing.domain.repository;

import com.novaplay.module.marketing.domain.model.TaskRecord;

import java.util.List;
import java.util.Optional;

public interface TaskRecordRepository {

    Optional<TaskRecord> findById(Long id);

    Optional<TaskRecord> findByUserAndTask(Long userId, Long taskId);

    List<TaskRecord> findByUserId(Long userId, String status, int offset, int limit);

    long countByUserId(Long userId, String status);

    TaskRecord save(TaskRecord record);

    void update(TaskRecord record);
}
