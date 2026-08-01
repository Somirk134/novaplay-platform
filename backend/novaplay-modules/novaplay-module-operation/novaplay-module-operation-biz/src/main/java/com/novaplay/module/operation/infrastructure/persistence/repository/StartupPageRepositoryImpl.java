package com.novaplay.module.operation.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.operation.domain.model.StartupPage;
import com.novaplay.module.operation.domain.repository.StartupPageRepository;
import com.novaplay.module.operation.infrastructure.converter.OperationPersistenceConverter;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.StartupPageDO;
import com.novaplay.module.operation.infrastructure.persistence.mapper.StartupPageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("!standalone")
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class StartupPageRepositoryImpl implements StartupPageRepository {
    private final StartupPageMapper mapper;

    @Override public List<StartupPage> findActiveByPlatform(String platform) {
        LocalDateTime now = LocalDateTime.now();
        return mapper.selectList(Wrappers.lambdaQuery(StartupPageDO.class)
                .eq(StartupPageDO::getPlatform, platform)
                .eq(StartupPageDO::getStatus, "ONLINE")
                .eq(StartupPageDO::getDeleted, 0)
                .le(StartupPageDO::getStartAt, now).ge(StartupPageDO::getEndAt, now)
                .orderByAsc(StartupPageDO::getSortOrder))
                .stream().map(OperationPersistenceConverter::toStartupPage).toList();
    }

    @Override public Optional<StartupPage> findById(Long id) {
        return Optional.ofNullable(OperationPersistenceConverter.toStartupPage(mapper.selectById(id)));
    }

    @Override public StartupPage save(StartupPage page) {
        StartupPageDO row = toDO(page);
        mapper.insert(row);
        return findById(row.getId()).orElseThrow();
    }

    @Override public void update(StartupPage page) { mapper.updateById(toDO(page)); }

    @Override public List<StartupPage> findAll() {
        return mapper.selectList(Wrappers.lambdaQuery(StartupPageDO.class)
                .eq(StartupPageDO::getDeleted, 0))
                .stream().map(OperationPersistenceConverter::toStartupPage).toList();
    }

    private StartupPageDO toDO(StartupPage page) {
        StartupPageDO d = new StartupPageDO();
        d.setId(page.getId());
        d.setPlatform(page.getPlatform());
        d.setTitle(page.getTitle());
        d.setMediaUrl(page.getMediaUrl());
        d.setMediaType(page.getMediaType());
        d.setDisplaySeconds(page.getDisplaySeconds());
        d.setSkipSeconds(page.getSkipSeconds());
        if (page.getLinkTarget() != null) {
            d.setLinkType(page.getLinkTarget().getLinkType());
            d.setLinkValue(page.getLinkTarget().getLinkValue());
        }
        if (page.getTimeWindow() != null) {
            d.setStartAt(page.getTimeWindow().getStartAt());
            d.setEndAt(page.getTimeWindow().getEndAt());
        }
        d.setStatus(page.getStatus());
        d.setSortOrder(page.getSortOrder());
        d.setExtJson(page.getExtJson());
        d.setDeleted(page.isDeleted() ? 1 : 0);
        return d;
    }
}
