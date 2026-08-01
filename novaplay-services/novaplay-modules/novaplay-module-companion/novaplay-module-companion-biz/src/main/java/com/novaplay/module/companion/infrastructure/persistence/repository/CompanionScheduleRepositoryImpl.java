package com.novaplay.module.companion.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.companion.domain.model.CompanionSchedule;
import com.novaplay.module.companion.domain.model.ScheduleDetail;
import com.novaplay.module.companion.domain.repository.CompanionScheduleRepository;
import com.novaplay.module.companion.infrastructure.converter.CompanionPersistenceConverter;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionScheduleDetailDO;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionScheduleDO;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionScheduleDetailMapper;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionScheduleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class CompanionScheduleRepositoryImpl implements CompanionScheduleRepository {

    private final CompanionScheduleMapper scheduleMapper;
    private final CompanionScheduleDetailMapper detailMapper;

    @Override
    public Optional<CompanionSchedule> findById(Long id) {
        CompanionScheduleDO d = scheduleMapper.selectById(id);
        return Optional.ofNullable(d).map(this::loadWithDetails);
    }

    @Override
    public List<CompanionSchedule> findByCompanionId(Long companionId) {
        return scheduleMapper.selectList(Wrappers.lambdaQuery(CompanionScheduleDO.class)
                        .eq(CompanionScheduleDO::getCompanionId, companionId))
                .stream().map(this::loadWithDetails).toList();
    }

    @Override
    public CompanionSchedule save(CompanionSchedule schedule) {
        CompanionScheduleDO d = CompanionPersistenceConverter.toScheduleDO(schedule);
        scheduleMapper.insert(d);
        saveDetails(d.getId(), schedule);
        return findById(d.getId()).orElseThrow();
    }

    @Override
    public void update(CompanionSchedule schedule) {
        CompanionScheduleDO d = CompanionPersistenceConverter.toScheduleDO(schedule);
        d.setId(schedule.getId());
        scheduleMapper.updateById(d);
        detailMapper.delete(Wrappers.lambdaQuery(CompanionScheduleDetailDO.class)
                .eq(CompanionScheduleDetailDO::getScheduleId, schedule.getId()));
        saveDetails(schedule.getId(), schedule);
    }

    private CompanionSchedule loadWithDetails(CompanionScheduleDO d) {
        List<ScheduleDetail> details = detailMapper.selectList(Wrappers.lambdaQuery(CompanionScheduleDetailDO.class)
                        .eq(CompanionScheduleDetailDO::getScheduleId, d.getId()))
                .stream().map(CompanionPersistenceConverter::toScheduleDetailDomain).toList();
        return CompanionPersistenceConverter.toScheduleDomain(d, details);
    }

    private void saveDetails(Long scheduleId, CompanionSchedule schedule) {
        for (ScheduleDetail detail : schedule.details()) {
            CompanionScheduleDetailDO dd = CompanionPersistenceConverter.toScheduleDetailDO(detail);
            dd.setScheduleId(scheduleId);
            detailMapper.insert(dd);
        }
    }
}
