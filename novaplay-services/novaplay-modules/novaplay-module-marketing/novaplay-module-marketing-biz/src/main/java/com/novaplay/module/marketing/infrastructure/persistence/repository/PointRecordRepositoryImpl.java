package com.novaplay.module.marketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.domain.repository.PointRecordRepository;
import com.novaplay.module.marketing.infrastructure.converter.MarketingPersistenceConverter;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.PointRecordDO;
import com.novaplay.module.marketing.infrastructure.persistence.mapper.PointRecordMapper;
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
public class PointRecordRepositoryImpl implements PointRecordRepository {
    private final PointRecordMapper mapper;

    @Override public Optional<PointRecord> findById(Long id) {
        return Optional.ofNullable(MarketingPersistenceConverter.toPointRecord(mapper.selectById(id)));
    }
    @Override public Optional<PointRecord> findByIdempotentKey(String idempotentKey) {
        return Optional.ofNullable(MarketingPersistenceConverter.toPointRecord(mapper.selectOne(
                Wrappers.lambdaQuery(PointRecordDO.class).eq(PointRecordDO::getIdempotentKey, idempotentKey)
                        .last("LIMIT 1"))));
    }
    @Override public List<PointRecord> findByUserId(Long userId, int offset, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(PointRecordDO.class)
                        .eq(PointRecordDO::getUserId, userId).eq(PointRecordDO::getDeleted, 0)
                        .orderByDesc(PointRecordDO::getCreateTime).last("LIMIT " + offset + "," + limit))
                .stream().map(MarketingPersistenceConverter::toPointRecord).toList();
    }
    @Override public long countByUserId(Long userId) {
        return mapper.selectCount(Wrappers.lambdaQuery(PointRecordDO.class)
                .eq(PointRecordDO::getUserId, userId).eq(PointRecordDO::getDeleted, 0));
    }
    @Override public PointRecord save(PointRecord record) {
        PointRecordDO row = MarketingPersistenceConverter.toPointRecordDO(record);
        mapper.insert(row);
        return MarketingPersistenceConverter.toPointRecord(row);
    }

}
