package com.novaplay.module.operation.domain.repository;

import com.novaplay.module.operation.domain.model.HomeConfiguration;
import java.util.Optional;

public interface HomeConfigurationRepository {
    Optional<HomeConfiguration> findPublishedByChannel(String channel);
    Optional<HomeConfiguration> findById(Long id);
    HomeConfiguration save(HomeConfiguration config);
    void update(HomeConfiguration config);
    void unpublishChannel(String channel);
}
