package com.novaplay.module.operation.domain.repository;

import com.novaplay.module.operation.domain.model.AppVersion;
import java.util.List;
import java.util.Optional;

public interface AppVersionRepository {
    Optional<AppVersion> findById(Long id);
    Optional<AppVersion> findLatestEffective(String platform);
    boolean existsByPlatformAndCode(String platform, int versionCode);
    List<AppVersion> findByPlatform(String platform);
    AppVersion save(AppVersion version);
    void update(AppVersion version);
}
