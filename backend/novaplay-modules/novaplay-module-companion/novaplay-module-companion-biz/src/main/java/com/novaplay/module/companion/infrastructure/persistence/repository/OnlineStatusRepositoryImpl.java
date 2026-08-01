package com.novaplay.module.companion.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.companion.domain.model.*;
import com.novaplay.module.companion.domain.repository.OnlineStatusRepository;
import com.novaplay.module.companion.infrastructure.converter.CompanionPersistenceConverter;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionOnlineStatusDO;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionOnlineStatusMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class OnlineStatusRepositoryImpl implements OnlineStatusRepository {

    private final CompanionOnlineStatusMapper mapper;

    @Override
    public Optional<OnlineStatus> findByCompanionId(Long companionId) {
        CompanionOnlineStatusDO found = mapper.selectOne(Wrappers.lambdaQuery(CompanionOnlineStatusDO.class)
                .eq(CompanionOnlineStatusDO::getCompanionId, companionId).last("LIMIT 1"));
        if (found == null) return Optional.empty();
        return Optional.of(CompanionPersistenceConverter.toOnlineDomain(found));
    }

    @Override
    public OnlineStatus save(OnlineStatus status) {
        CompanionOnlineStatusDO d = CompanionPersistenceConverter.toOnlineDO(status);
        mapper.insert(d);
        return CompanionPersistenceConverter.toOnlineDomain(mapper.selectById(d.getId()));
    }

    @Override
    public void update(OnlineStatus status) {
        CompanionOnlineStatusDO d = CompanionPersistenceConverter.toOnlineDO(status);
        d.setId(status.getId());
        mapper.updateById(d);
    }
}
