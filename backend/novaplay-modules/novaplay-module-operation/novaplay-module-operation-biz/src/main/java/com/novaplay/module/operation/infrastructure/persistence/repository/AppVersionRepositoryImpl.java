package com.novaplay.module.operation.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.operation.domain.enums.AppVersionStatus;
import com.novaplay.module.operation.domain.model.AppVersion;
import com.novaplay.module.operation.domain.repository.AppVersionRepository;
import com.novaplay.module.operation.infrastructure.converter.OperationPersistenceConverter;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.AppVersionDO;
import com.novaplay.module.operation.infrastructure.persistence.mapper.AppVersionMapper;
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
public class AppVersionRepositoryImpl implements AppVersionRepository {
    private final AppVersionMapper mapper;

    @Override public Optional<AppVersion> findById(Long id) {
        return Optional.ofNullable(OperationPersistenceConverter.toAppVersion(mapper.selectById(id)));
    }

    @Override public Optional<AppVersion> findLatestEffective(String platform) {
        AppVersionDO row = mapper.selectOne(Wrappers.lambdaQuery(AppVersionDO.class)
                .eq(AppVersionDO::getPlatform, platform)
                .in(AppVersionDO::getStatus, AppVersionStatus.GRAY.name(), AppVersionStatus.RELEASED.name())
                .eq(AppVersionDO::getDeleted, 0)
                .orderByDesc(AppVersionDO::getVersionCode).last("LIMIT 1"));
        return Optional.ofNullable(OperationPersistenceConverter.toAppVersion(row));
    }

    @Override public boolean existsByPlatformAndCode(String platform, int versionCode) {
        return mapper.selectCount(Wrappers.lambdaQuery(AppVersionDO.class)
                .eq(AppVersionDO::getPlatform, platform)
                .eq(AppVersionDO::getVersionCode, versionCode)
                .eq(AppVersionDO::getDeleted, 0)) > 0;
    }

    @Override public List<AppVersion> findByPlatform(String platform) {
        return mapper.selectList(Wrappers.lambdaQuery(AppVersionDO.class)
                .eq(AppVersionDO::getPlatform, platform).eq(AppVersionDO::getDeleted, 0)
                .orderByDesc(AppVersionDO::getVersionCode))
                .stream().map(OperationPersistenceConverter::toAppVersion).toList();
    }

    @Override public AppVersion save(AppVersion version) {
        AppVersionDO row = toDO(version);
        mapper.insert(row);
        return findById(row.getId()).orElseThrow();
    }

    @Override public void update(AppVersion version) { mapper.updateById(toDO(version)); }

    private AppVersionDO toDO(AppVersion v) {
        AppVersionDO d = new AppVersionDO();
        d.setId(v.getId());
        d.setPlatform(v.getPlatform());
        d.setVersionName(v.getVersionName());
        d.setVersionCode(v.getVersionCode());
        d.setReleaseChannel(v.getReleaseChannel());
        d.setStatus(v.getStatus().name());
        d.setForceUpdate(v.isForceUpdate());
        d.setMinSupportVersionCode(v.getMinSupportVersionCode());
        d.setDownloadUrl(v.getDownloadUrl());
        d.setGrayRatio(v.getGrayRatio());
        d.setReleaseNotes(v.getReleaseNotes());
        d.setPublishedAt(v.getPublishedAt());
        d.setExtJson(v.getExtJson());
        d.setDeleted(v.isDeleted() ? 1 : 0);
        return d;
    }
}
