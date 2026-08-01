package com.novaplay.module.marketing.domain.repository;

import com.novaplay.module.marketing.domain.model.Task;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {

    Optional<Task> findById(Long id);

    Optional<Task> findByCode(String taskCode);

    List<Task> findByTypeAndStatus(String taskType, String status, int offset, int limit);

    long countByTypeAndStatus(String taskType, String status);

    Task save(Task task);

    void update(Task task);
}
