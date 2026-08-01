package com.novaplay.module.companion.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.companion.domain.model.*;
import com.novaplay.module.companion.domain.repository.AcceptStatusRepository;
import com.novaplay.module.companion.infrastructure.converter.CompanionPersistenceConverter;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionAcceptStatusDO;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionAcceptStatusMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class AcceptStatusRepositoryImpl implements AcceptStatusRepository {

    private final CompanionAcceptStatusMapper mapper;

    @Override
    public Optional<AcceptStatus> findByCompanionId(Long companionId) {
        CompanionAcceptStatusDO found = mapper.selectOne(Wrappers.lambdaQuery(CompanionAcceptStatusDO.class)
                .eq(CompanionAcceptStatusDO::getCompanionId, companionId).last("LIMIT 1"));
        if (found == null) return Optional.empty();
        return Optional.of(CompanionPersistenceConverter.toAcceptDomain(found));
    }

    @Override
    public AcceptStatus save(AcceptStatus status) {
        CompanionAcceptStatusDO d = CompanionPersistenceConverter.toAcceptDO(status);
        mapper.insert(d);
        return CompanionPersistenceConverter.toAcceptDomain(mapper.selectById(d.getId()));
    }

    @Override
    public void update(AcceptStatus status) {
        CompanionAcceptStatusDO d = CompanionPersistenceConverter.toAcceptDO(status);
        d.setId(status.getId());
        mapper.updateById(d);
    }
}
