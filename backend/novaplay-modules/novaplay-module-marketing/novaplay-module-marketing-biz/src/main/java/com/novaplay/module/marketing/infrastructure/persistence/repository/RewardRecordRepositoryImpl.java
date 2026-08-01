package com.novaplay.module.marketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.domain.repository.RewardRecordRepository;
import com.novaplay.module.marketing.infrastructure.converter.MarketingPersistenceConverter;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.RewardRecordDO;
import com.novaplay.module.marketing.infrastructure.persistence.mapper.RewardRecordMapper;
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
public class RewardRecordRepositoryImpl implements RewardRecordRepository {
    private final RewardRecordMapper mapper;

    @Override public Optional<RewardRecord> findById(Long id) {
        return Optional.ofNullable(MarketingPersistenceConverter.toRewardRecord(mapper.selectById(id)));
    }
    @Override public Optional<RewardRecord> findByIdempotentKey(String idempotentKey) {
        return Optional.ofNullable(MarketingPersistenceConverter.toRewardRecord(mapper.selectOne(
                Wrappers.lambdaQuery(RewardRecordDO.class).eq(RewardRecordDO::getIdempotentKey, idempotentKey)
                        .last("LIMIT 1"))));
    }
    @Override public List<RewardRecord> findByUserId(Long userId, String rewardType, int offset, int limit) {
        var q = Wrappers.lambdaQuery(RewardRecordDO.class).eq(RewardRecordDO::getUserId, userId)
                .eq(RewardRecordDO::getDeleted, 0);
        if (rewardType != null) q.eq(RewardRecordDO::getRewardType, rewardType);
        q.orderByDesc(RewardRecordDO::getCreateTime).last("LIMIT " + offset + "," + limit);
        return mapper.selectList(q).stream().map(MarketingPersistenceConverter::toRewardRecord).toList();
    }
    @Override public RewardRecord save(RewardRecord record) {
        RewardRecordDO row = MarketingPersistenceConverter.toRewardRecordDO(record);
        mapper.insert(row);
        return MarketingPersistenceConverter.toRewardRecord(row);
    }
    @Override public void update(RewardRecord record) {
        mapper.updateById(MarketingPersistenceConverter.toRewardRecordDO(record));
    }

}
