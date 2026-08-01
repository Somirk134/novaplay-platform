package com.novaplay.module.studio.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.studio.domain.enums.ApplyStatus;
import com.novaplay.module.studio.domain.model.StudioApply;
import com.novaplay.module.studio.domain.repository.StudioApplyRepository;
import com.novaplay.module.studio.infrastructure.converter.StudioPersistenceConverter;
import com.novaplay.module.studio.infrastructure.persistence.dataobject.StudioApplyDO;
import com.novaplay.module.studio.infrastructure.persistence.mapper.StudioApplyMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class StudioApplyRepositoryImpl implements StudioApplyRepository {

    private final StudioApplyMapper mapper;

    @Override
    public Optional<StudioApply> findById(Long id) {
        return Optional.ofNullable(mapper.selectById(id)).map(StudioPersistenceConverter::toApplyDomain);
    }

    @Override
    public Optional<StudioApply> findPendingByUserId(Long userId) {
        StudioApplyDO d = mapper.selectOne(Wrappers.lambdaQuery(StudioApplyDO.class)
                .eq(StudioApplyDO::getUserId, userId)
                .eq(StudioApplyDO::getStatus, ApplyStatus.PENDING.name())
                .last("LIMIT 1"));
        return Optional.ofNullable(d).map(StudioPersistenceConverter::toApplyDomain);
    }

    @Override
    public StudioApply save(StudioApply apply) {
        StudioApplyDO d = StudioPersistenceConverter.toApplyDO(apply);
        mapper.insert(d);
        return findById(d.getId()).orElseThrow();
    }

    @Override
    public void update(StudioApply apply) {
        StudioApplyDO d = StudioPersistenceConverter.toApplyDO(apply);
        d.setId(apply.getId());
        mapper.updateById(d);
    }
}
