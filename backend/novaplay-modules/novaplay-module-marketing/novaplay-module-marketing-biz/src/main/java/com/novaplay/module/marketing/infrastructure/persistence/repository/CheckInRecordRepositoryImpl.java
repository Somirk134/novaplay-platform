package com.novaplay.module.marketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.domain.repository.CheckInRecordRepository;
import com.novaplay.module.marketing.infrastructure.converter.MarketingPersistenceConverter;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.CheckInRecordDO;
import com.novaplay.module.marketing.infrastructure.persistence.mapper.CheckInRecordMapper;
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
public class CheckInRecordRepositoryImpl implements CheckInRecordRepository {
    private final CheckInRecordMapper mapper;

    @Override public Optional<CheckInRecord> findById(Long id) {
        return Optional.ofNullable(MarketingPersistenceConverter.toCheckInRecord(mapper.selectById(id)));
    }
    @Override public Optional<CheckInRecord> findByUserAndDate(Long userId, java.time.LocalDate checkinDate) {
        return Optional.ofNullable(MarketingPersistenceConverter.toCheckInRecord(mapper.selectOne(
                Wrappers.lambdaQuery(CheckInRecordDO.class).eq(CheckInRecordDO::getUserId, userId)
                        .eq(CheckInRecordDO::getCheckinDate, checkinDate).eq(CheckInRecordDO::getDeleted, 0)
                        .last("LIMIT 1"))));
    }
    @Override public Optional<CheckInRecord> findLatestByUserId(Long userId) {
        return Optional.ofNullable(MarketingPersistenceConverter.toCheckInRecord(mapper.selectOne(
                Wrappers.lambdaQuery(CheckInRecordDO.class).eq(CheckInRecordDO::getUserId, userId)
                        .eq(CheckInRecordDO::getDeleted, 0).orderByDesc(CheckInRecordDO::getCheckinDate)
                        .last("LIMIT 1"))));
    }
    @Override public List<CheckInRecord> findByUserId(Long userId, java.time.LocalDate from, java.time.LocalDate to, int offset, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(CheckInRecordDO.class)
                .eq(CheckInRecordDO::getUserId, userId)
                .ge(from != null, CheckInRecordDO::getCheckinDate, from)
                .le(to != null, CheckInRecordDO::getCheckinDate, to)
                .eq(CheckInRecordDO::getDeleted, 0)
                .orderByDesc(CheckInRecordDO::getCheckinDate)
                .last("LIMIT " + offset + "," + limit))
                .stream().map(MarketingPersistenceConverter::toCheckInRecord).toList();
    }
    @Override public long countByUserId(Long userId, java.time.LocalDate from, java.time.LocalDate to) {
        return mapper.selectCount(Wrappers.lambdaQuery(CheckInRecordDO.class)
                .eq(CheckInRecordDO::getUserId, userId)
                .ge(from != null, CheckInRecordDO::getCheckinDate, from)
                .le(to != null, CheckInRecordDO::getCheckinDate, to)
                .eq(CheckInRecordDO::getDeleted, 0));
    }
    @Override public CheckInRecord save(CheckInRecord record) {
        CheckInRecordDO row = MarketingPersistenceConverter.toCheckInRecordDO(record);
        mapper.insert(row);
        return MarketingPersistenceConverter.toCheckInRecord(row);
    }

}
