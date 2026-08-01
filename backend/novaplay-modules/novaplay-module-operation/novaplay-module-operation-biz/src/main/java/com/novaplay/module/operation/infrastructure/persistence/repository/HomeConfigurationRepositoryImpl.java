package com.novaplay.module.operation.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.operation.domain.enums.HomeConfigStatus;
import com.novaplay.module.operation.domain.model.HomeConfiguration;
import com.novaplay.module.operation.domain.repository.HomeConfigurationRepository;
import com.novaplay.module.operation.infrastructure.converter.OperationPersistenceConverter;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.HomeConfigurationDO;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.HomeModuleDO;
import com.novaplay.module.operation.infrastructure.persistence.mapper.HomeConfigurationMapper;
import com.novaplay.module.operation.infrastructure.persistence.mapper.HomeModuleMapper;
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
public class HomeConfigurationRepositoryImpl implements HomeConfigurationRepository {
    private final HomeConfigurationMapper mapper;
    private final HomeModuleMapper moduleMapper;

    private HomeConfiguration load(HomeConfigurationDO row) {
        if (row == null) return null;
        List<HomeModuleDO> modules = moduleMapper.selectList(Wrappers.lambdaQuery(HomeModuleDO.class)
                .eq(HomeModuleDO::getConfigId, row.getId()).eq(HomeModuleDO::getDeleted, 0)
                .orderByAsc(HomeModuleDO::getSortOrder));
        return OperationPersistenceConverter.toHomeConfig(row, modules);
    }

    @Override public Optional<HomeConfiguration> findPublishedByChannel(String channel) {
        HomeConfigurationDO row = mapper.selectOne(Wrappers.lambdaQuery(HomeConfigurationDO.class)
                .eq(HomeConfigurationDO::getChannel, channel)
                .eq(HomeConfigurationDO::getStatus, HomeConfigStatus.PUBLISHED.name())
                .eq(HomeConfigurationDO::getDeleted, 0)
                .orderByDesc(HomeConfigurationDO::getPublishedAt).last("LIMIT 1"));
        return Optional.ofNullable(load(row));
    }

    @Override public Optional<HomeConfiguration> findById(Long id) {
        return Optional.ofNullable(load(mapper.selectById(id)));
    }

    @Override public HomeConfiguration save(HomeConfiguration config) {
        HomeConfigurationDO row = new HomeConfigurationDO();
        row.setChannel(config.getChannel());
        row.setConfigName(config.getConfigName());
        row.setStatus(config.getStatus().name());
        row.setTabConfigJson(config.getTabConfigJson());
        row.setFeedConfigJson(config.getFeedConfigJson());
        row.setDecorationJson(config.getDecorationJson());
        row.setPublishedAt(config.getPublishedAt());
        row.setExtJson(config.getExtJson());
        row.setDeleted(0);
        mapper.insert(row);
        saveModules(row.getId(), config);
        return findById(row.getId()).orElseThrow();
    }

    @Override public void update(HomeConfiguration config) {
        HomeConfigurationDO row = new HomeConfigurationDO();
        row.setId(config.getId());
        row.setChannel(config.getChannel());
        row.setConfigName(config.getConfigName());
        row.setStatus(config.getStatus().name());
        row.setTabConfigJson(config.getTabConfigJson());
        row.setFeedConfigJson(config.getFeedConfigJson());
        row.setDecorationJson(config.getDecorationJson());
        row.setPublishedAt(config.getPublishedAt());
        row.setExtJson(config.getExtJson());
        row.setDeleted(config.isDeleted() ? 1 : 0);
        mapper.updateById(row);
        moduleMapper.delete(Wrappers.lambdaQuery(HomeModuleDO.class).eq(HomeModuleDO::getConfigId, config.getId()));
        saveModules(config.getId(), config);
    }

    @Override public void unpublishChannel(String channel) {
        mapper.update(null, Wrappers.lambdaUpdate(HomeConfigurationDO.class)
                .eq(HomeConfigurationDO::getChannel, channel)
                .eq(HomeConfigurationDO::getStatus, HomeConfigStatus.PUBLISHED.name())
                .set(HomeConfigurationDO::getStatus, HomeConfigStatus.DRAFT.name()));
    }

    private void saveModules(Long configId, HomeConfiguration config) {
        if (config.getModules() == null) return;
        for (var m : config.getModules()) {
            HomeModuleDO d = new HomeModuleDO();
            d.setConfigId(configId);
            d.setModuleCode(m.getModuleCode());
            d.setModuleType(m.getModuleType());
            d.setTitle(m.getTitle());
            d.setSortOrder(m.getSortOrder());
            d.setVisible(m.isVisible());
            d.setModuleJson(m.getModuleJson());
            moduleMapper.insert(d);
        }
    }
}
