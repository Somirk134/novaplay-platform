package com.novaplay.module.game.config;

import com.novaplay.module.game.domain.repository.GameCategoryRelRepository;
import com.novaplay.module.game.domain.repository.GameCategoryRepository;
import com.novaplay.module.game.domain.repository.GameRepository;
import com.novaplay.module.game.domain.service.GameCatalogDomainService;
import com.novaplay.module.game.domain.service.GameVersionDomainService;
import com.novaplay.module.game.domain.repository.GameVersionRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * game module Spring configuration: registers framework-agnostic domain services
 * and component-scans web/admin adapters in this module.
 */
@Configuration
@ComponentScan(basePackages = "com.novaplay.module.game")
public class GameModuleConfiguration {

    @Bean
    public GameCatalogDomainService gameCatalogDomainService(
            GameRepository gameRepository,
            GameCategoryRepository categoryRepository,
            GameCategoryRelRepository categoryRelRepository) {
        return new GameCatalogDomainService(gameRepository, categoryRepository, categoryRelRepository);
    }

    @Bean
    public GameVersionDomainService gameVersionDomainService(
            GameRepository gameRepository,
            GameVersionRepository versionRepository) {
        return new GameVersionDomainService(gameRepository, versionRepository);
    }
}
