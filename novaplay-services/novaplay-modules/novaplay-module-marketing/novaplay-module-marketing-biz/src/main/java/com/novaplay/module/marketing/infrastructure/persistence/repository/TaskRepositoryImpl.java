package com.novaplay.module.marketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.domain.repository.TaskRepository;
import com.novaplay.module.marketing.infrastructure.converter.MarketingPersistenceConverter;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.TaskDO;
import com.novaplay.module.marketing.infrastructure.persistence.mapper.TaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("!standalone")
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class TaskRepositoryImpl implements TaskRepository {
    private final TaskMapper mapper;

    @Override public Optional<Task> findById(Long id) {
        return Optional.ofNullable(MarketingPersistenceConverter.toTask(mapper.selectById(id)));
    }
    @Override public Optional<Task> findByCode(String taskCode) {
        return Optional.ofNullable(MarketingPersistenceConverter.toTask(mapper.selectOne(
                Wrappers.lambdaQuery(TaskDO.class).eq(TaskDO::getTaskCode, taskCode)
                        .eq(TaskDO::getDeleted, 0).last("LIMIT 1"))));
    }
    @Override public List<Task> findByTypeAndStatus(String taskType, String status, int offset, int limit) {
        var q = Wrappers.lambdaQuery(TaskDO.class).eq(TaskDO::getDeleted, 0);
        if (taskType != null) q.eq(TaskDO::getTaskType, taskType);
        if (status != null) q.eq(TaskDO::getStatus, status);
        q.orderByDesc(TaskDO::getCreateTime).last("LIMIT " + offset + "," + limit);
        return mapper.selectList(q).stream().map(MarketingPersistenceConverter::toTask).toList();
    }
    @Override public long countByTypeAndStatus(String taskType, String status) {
        var q = Wrappers.lambdaQuery(TaskDO.class).eq(TaskDO::getDeleted, 0);
        if (taskType != null) q.eq(TaskDO::getTaskType, taskType);
        if (status != null) q.eq(TaskDO::getStatus, status);
        return mapper.selectCount(q);
    }
    @Override public Task save(Task task) {
        TaskDO row = MarketingPersistenceConverter.toTaskDO(task);
        mapper.insert(row);
        return MarketingPersistenceConverter.toTask(row);
    }
    @Override public void update(Task task) {
        mapper.updateById(MarketingPersistenceConverter.toTaskDO(task));
    }

}
