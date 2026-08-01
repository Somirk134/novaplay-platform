package com.novaplay.module.marketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.domain.repository.TaskRecordRepository;
import com.novaplay.module.marketing.infrastructure.converter.MarketingPersistenceConverter;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.TaskRecordDO;
import com.novaplay.module.marketing.infrastructure.persistence.mapper.TaskRecordMapper;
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
public class TaskRecordRepositoryImpl implements TaskRecordRepository {
    private final TaskRecordMapper mapper;

    @Override public Optional<TaskRecord> findById(Long id) {
        return Optional.ofNullable(MarketingPersistenceConverter.toTaskRecord(mapper.selectById(id)));
    }
    @Override public Optional<TaskRecord> findByUserAndTask(Long userId, Long taskId) {
        return Optional.ofNullable(MarketingPersistenceConverter.toTaskRecord(mapper.selectOne(
                Wrappers.lambdaQuery(TaskRecordDO.class).eq(TaskRecordDO::getUserId, userId)
                        .eq(TaskRecordDO::getTaskId, taskId).eq(TaskRecordDO::getDeleted, 0).last("LIMIT 1"))));
    }
    @Override public List<TaskRecord> findByUserId(Long userId, String status, int offset, int limit) {
        var q = Wrappers.lambdaQuery(TaskRecordDO.class).eq(TaskRecordDO::getUserId, userId)
                .eq(TaskRecordDO::getDeleted, 0);
        if (status != null) q.eq(TaskRecordDO::getStatus, status);
        q.orderByDesc(TaskRecordDO::getCreateTime).last("LIMIT " + offset + "," + limit);
        return mapper.selectList(q).stream().map(MarketingPersistenceConverter::toTaskRecord).toList();
    }
    @Override public long countByUserId(Long userId, String status) {
        var q = Wrappers.lambdaQuery(TaskRecordDO.class).eq(TaskRecordDO::getUserId, userId)
                .eq(TaskRecordDO::getDeleted, 0);
        if (status != null) q.eq(TaskRecordDO::getStatus, status);
        return mapper.selectCount(q);
    }
    @Override public TaskRecord save(TaskRecord record) {
        TaskRecordDO row = MarketingPersistenceConverter.toTaskRecordDO(record);
        mapper.insert(row);
        return MarketingPersistenceConverter.toTaskRecord(row);
    }
    @Override public void update(TaskRecord record) {
        mapper.updateById(MarketingPersistenceConverter.toTaskRecordDO(record));
    }

}
