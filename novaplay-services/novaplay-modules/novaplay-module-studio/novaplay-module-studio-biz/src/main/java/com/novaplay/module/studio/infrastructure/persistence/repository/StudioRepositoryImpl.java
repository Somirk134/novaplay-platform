package com.novaplay.module.studio.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.studio.domain.enums.StudioStatus;
import com.novaplay.module.studio.domain.model.Studio;
import com.novaplay.module.studio.domain.repository.StudioRepository;
import com.novaplay.module.studio.infrastructure.converter.StudioPersistenceConverter;
import com.novaplay.module.studio.infrastructure.persistence.dataobject.StudioStudioDO;
import com.novaplay.module.studio.infrastructure.persistence.mapper.StudioStudioMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class StudioRepositoryImpl implements StudioRepository {

    private final StudioStudioMapper mapper;

    @Override
    public Optional<Studio> findById(Long id) {
        return Optional.ofNullable(mapper.selectById(id)).map(StudioPersistenceConverter::toStudioDomain);
    }

    @Override
    public Optional<Studio> findByOwnerId(Long ownerId) {
        StudioStudioDO found = mapper.selectOne(Wrappers.lambdaQuery(StudioStudioDO.class)
                .eq(StudioStudioDO::getOwnerId, ownerId).last("LIMIT 1"));
        return Optional.ofNullable(found).map(StudioPersistenceConverter::toStudioDomain);
    }

    @Override
    public Optional<Studio> findByStudioNo(String studioNo) {
        StudioStudioDO found = mapper.selectOne(Wrappers.lambdaQuery(StudioStudioDO.class)
                .eq(StudioStudioDO::getStudioNo, studioNo).last("LIMIT 1"));
        return Optional.ofNullable(found).map(StudioPersistenceConverter::toStudioDomain);
    }

    @Override
    public boolean existsByOwnerId(Long ownerId) {
        return mapper.selectCount(Wrappers.lambdaQuery(StudioStudioDO.class)
                .eq(StudioStudioDO::getOwnerId, ownerId)) > 0;
    }

    @Override
    public List<Studio> findActive(int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(StudioStudioDO.class)
                        .eq(StudioStudioDO::getStatus, StudioStatus.ACTIVE.name())
                        .orderByDesc(StudioStudioDO::getTotalIncome)
                        .last("LIMIT " + limit))
                .stream().map(StudioPersistenceConverter::toStudioDomain).toList();
    }

    @Override
    public List<Studio> findRecommended(int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(StudioStudioDO.class)
                        .eq(StudioStudioDO::getStatus, StudioStatus.ACTIVE.name())
                        .orderByDesc(StudioStudioDO::getAvgRating)
                        .last("LIMIT " + limit))
                .stream().map(StudioPersistenceConverter::toStudioDomain).toList();
    }

    @Override
    public Studio save(Studio studio) {
        StudioStudioDO d = StudioPersistenceConverter.toStudioDO(studio);
        mapper.insert(d);
        return StudioPersistenceConverter.toStudioDomain(mapper.selectById(d.getId()));
    }

    @Override
    public void update(Studio studio) {
        StudioStudioDO d = StudioPersistenceConverter.toStudioDO(studio);
        d.setId(studio.getId());
        mapper.updateById(d);
    }
}
