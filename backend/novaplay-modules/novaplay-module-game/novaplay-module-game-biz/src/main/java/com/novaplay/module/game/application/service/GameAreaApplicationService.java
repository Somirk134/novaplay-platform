package com.novaplay.module.game.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.game.application.assembler.GameAssembler;
import com.novaplay.module.game.application.command.CreateAreaCommand;
import com.novaplay.module.game.application.dto.AreaDTO;
import com.novaplay.module.game.domain.enums.AreaStatus;
import com.novaplay.module.game.domain.event.AreaCreatedEvent;
import com.novaplay.module.game.domain.gateway.GameCacheGateway;
import com.novaplay.module.game.domain.model.GameArea;
import com.novaplay.module.game.domain.model.vo.SortOrder;
import com.novaplay.module.game.domain.repository.GameAreaRepository;
import com.novaplay.module.game.domain.service.GameCatalogDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GameAreaApplicationService {

    private final GameAreaRepository areaRepository;
    private final GameCatalogDomainService catalogDomainService;
    private final GameAssembler assembler;
    private final DomainEventPublisher eventPublisher;
    private final GameCacheGateway cacheGateway;

    @Transactional(rollbackFor = Exception.class)
    public AreaDTO createArea(Long gameId, CreateAreaCommand command) {
        catalogDomainService.requireGame(gameId);
        GameArea area = areaRepository.save(GameArea.builder()
                .gameId(gameId)
                .areaCode(command.areaCode())
                .areaName(command.areaName())
                .status(AreaStatus.ENABLED)
                .sortOrder(SortOrder.of(command.sortOrder()))
                .build());
        eventPublisher.publish(new AreaCreatedEvent(gameId, area.getId(), area.getAreaCode()));
        cacheGateway.evictGame(gameId);
        return assembler.toAreaDTO(area);
    }

    public java.util.List<AreaDTO> listAreas(Long gameId) {
        catalogDomainService.requireGame(gameId);
        return areaRepository.findByGameId(gameId).stream().map(assembler::toAreaDTO).toList();
    }
}
