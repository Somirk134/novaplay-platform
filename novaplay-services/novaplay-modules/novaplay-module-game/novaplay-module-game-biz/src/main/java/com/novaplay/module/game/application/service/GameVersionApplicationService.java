package com.novaplay.module.game.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.game.application.assembler.GameAssembler;
import com.novaplay.module.game.application.command.CreateVersionCommand;
import com.novaplay.module.game.application.dto.VersionDTO;
import com.novaplay.module.game.domain.enums.VersionStatus;
import com.novaplay.module.game.domain.event.VersionPublishedEvent;
import com.novaplay.module.game.domain.gateway.GameCacheGateway;
import com.novaplay.module.game.domain.model.GameVersion;
import com.novaplay.module.game.domain.repository.GameVersionRepository;
import com.novaplay.module.game.domain.service.GameCatalogDomainService;
import com.novaplay.module.game.domain.service.GameVersionDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GameVersionApplicationService {

    private final GameVersionRepository versionRepository;
    private final GameCatalogDomainService catalogDomainService;
    private final GameVersionDomainService versionDomainService;
    private final GameAssembler assembler;
    private final DomainEventPublisher eventPublisher;
    private final GameCacheGateway cacheGateway;

    @Transactional(rollbackFor = Exception.class)
    public VersionDTO createVersion(Long gameId, CreateVersionCommand command) {
        catalogDomainService.requireGame(gameId);
        GameVersion version = versionRepository.save(GameVersion.builder()
                .gameId(gameId)
                .versionCode(command.versionCode())
                .versionName(command.versionName())
                .status(VersionStatus.DRAFT)
                .build());
        cacheGateway.evictGame(gameId);
        return assembler.toVersionDTO(version);
    }

    @Transactional(rollbackFor = Exception.class)
    public VersionDTO publishVersion(Long gameId, Long versionId) {
        catalogDomainService.requireGame(gameId);
        GameVersion version = versionDomainService.publishVersion(versionId);
        eventPublisher.publish(new VersionPublishedEvent(
                gameId, version.getId(), version.getVersionCode()));
        cacheGateway.evictGame(gameId);
        return assembler.toVersionDTO(version);
    }

    public List<VersionDTO> listVersions(Long gameId) {
        catalogDomainService.requireGame(gameId);
        return versionRepository.findByGameId(gameId).stream().map(assembler::toVersionDTO).toList();
    }
}
