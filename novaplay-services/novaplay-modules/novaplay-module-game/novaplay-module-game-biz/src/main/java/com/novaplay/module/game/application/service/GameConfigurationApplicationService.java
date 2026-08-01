package com.novaplay.module.game.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.game.application.assembler.GameAssembler;
import com.novaplay.module.game.application.command.UpdateConfigurationCommand;
import com.novaplay.module.game.application.dto.ConfigurationDTO;
import com.novaplay.module.game.domain.enums.MaintenanceStatus;
import com.novaplay.module.game.domain.event.GameUpdatedEvent;
import com.novaplay.module.game.domain.gateway.GameCacheGateway;
import com.novaplay.module.game.domain.model.Game;
import com.novaplay.module.game.domain.model.GameConfiguration;
import com.novaplay.module.game.domain.repository.GameConfigurationRepository;
import com.novaplay.module.game.domain.repository.GameRepository;
import com.novaplay.module.game.domain.service.GameCatalogDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GameConfigurationApplicationService {

    private final GameConfigurationRepository configurationRepository;
    private final GameRepository gameRepository;
    private final GameCatalogDomainService catalogDomainService;
    private final GameAssembler assembler;
    private final DomainEventPublisher eventPublisher;
    private final GameCacheGateway cacheGateway;

    @Transactional(rollbackFor = Exception.class)
    public ConfigurationDTO upsertConfiguration(Long gameId, UpdateConfigurationCommand command) {
        Game game = catalogDomainService.requireGame(gameId);
        GameConfiguration existing = configurationRepository.findByGameId(gameId).orElse(null);
        GameConfiguration config;
        if (existing != null) {
            config = GameConfiguration.builder()
                    .id(existing.getId())
                    .gameId(gameId)
                    .configKey(command.configKey())
                    .configValue(command.configValue())
                    .maintenanceStatus(MaintenanceStatus.valueOf(command.maintenanceStatus()))
                    .build();
            configurationRepository.update(config);
        } else {
            config = configurationRepository.save(GameConfiguration.builder()
                    .gameId(gameId)
                    .configKey(command.configKey())
                    .configValue(command.configValue())
                    .maintenanceStatus(MaintenanceStatus.valueOf(command.maintenanceStatus()))
                    .build());
        }
        game.updateConfiguration(config.getId());
        gameRepository.update(game);
        eventPublisher.publish(new GameUpdatedEvent(gameId));
        cacheGateway.evictGame(gameId);
        return assembler.toConfigurationDTO(config);
    }

    public ConfigurationDTO getConfiguration(Long gameId) {
        catalogDomainService.requireGame(gameId);
        return configurationRepository.findByGameId(gameId)
                .map(assembler::toConfigurationDTO)
                .orElse(null);
    }
}
