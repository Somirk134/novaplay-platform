package com.novaplay.module.operation.domain.repository;

import com.novaplay.module.operation.domain.model.StartupPage;
import java.util.List;
import java.util.Optional;

public interface StartupPageRepository {
    List<StartupPage> findActiveByPlatform(String platform);
    Optional<StartupPage> findById(Long id);
    StartupPage save(StartupPage page);
    void update(StartupPage page);
    List<StartupPage> findAll();
}
