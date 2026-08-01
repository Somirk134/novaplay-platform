package com.novaplay.module.companion.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.companion.domain.enums.CompanionStatus;
import com.novaplay.module.companion.domain.model.Companion;
import com.novaplay.module.companion.domain.repository.CompanionRepository;
import com.novaplay.module.companion.infrastructure.converter.CompanionPersistenceConverter;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionCompanionDO;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionCompanionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class CompanionRepositoryImpl implements CompanionRepository {

    private final CompanionCompanionMapper mapper;

    @Override
    public Optional<Companion> findById(Long id) {
        return Optional.ofNullable(mapper.selectById(id)).map(CompanionPersistenceConverter::toCompanionDomain);
    }

    @Override
    public Optional<Companion> findByUserId(Long userId) {
        CompanionCompanionDO found = mapper.selectOne(Wrappers.lambdaQuery(CompanionCompanionDO.class)
                .eq(CompanionCompanionDO::getUserId, userId).last("LIMIT 1"));
        return Optional.ofNullable(found).map(CompanionPersistenceConverter::toCompanionDomain);
    }

    @Override
    public boolean existsByUserId(Long userId) {
        return mapper.selectCount(Wrappers.lambdaQuery(CompanionCompanionDO.class)
                .eq(CompanionCompanionDO::getUserId, userId)) > 0;
    }

    @Override
    public List<Companion> findCertified(int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(CompanionCompanionDO.class)
                        .eq(CompanionCompanionDO::getStatus, CompanionStatus.CERTIFIED.name())
                        .orderByDesc(CompanionCompanionDO::getCertifiedAt)
                        .last("LIMIT " + limit))
                .stream().map(CompanionPersistenceConverter::toCompanionDomain).toList();
    }

    @Override
    public Companion save(Companion companion) {
        CompanionCompanionDO d = CompanionPersistenceConverter.toCompanionDO(companion);
        mapper.insert(d);
        return CompanionPersistenceConverter.toCompanionDomain(mapper.selectById(d.getId()));
    }

    @Override
    public void update(Companion companion) {
        CompanionCompanionDO d = CompanionPersistenceConverter.toCompanionDO(companion);
        d.setId(companion.getId());
        mapper.updateById(d);
    }
}
