package com.novaplay.module.game.application.service;

import com.novaplay.module.game.application.assembler.GameAssembler;
import com.novaplay.module.game.application.command.CreatePositionCommand;
import com.novaplay.module.game.application.dto.PositionDTO;
import com.novaplay.module.game.domain.enums.PositionStatus;
import com.novaplay.module.game.domain.gateway.GameCacheGateway;
import com.novaplay.module.game.domain.model.GamePosition;
import com.novaplay.module.game.domain.model.vo.SortOrder;
import com.novaplay.module.game.domain.repository.GamePositionRepository;
import com.novaplay.module.game.domain.service.GameCatalogDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GamePositionApplicationService {

    private final GamePositionRepository positionRepository;
    private final GameCatalogDomainService catalogDomainService;
    private final GameAssembler assembler;
    private final GameCacheGateway cacheGateway;

    @Transactional(rollbackFor = Exception.class)
    public PositionDTO createPosition(Long gameId, CreatePositionCommand command) {
        catalogDomainService.requireGame(gameId);
        GamePosition position = positionRepository.save(GamePosition.builder()
                .gameId(gameId)
                .positionCode(command.positionCode())
                .positionName(command.positionName())
                .status(PositionStatus.ENABLED)
                .sortOrder(SortOrder.of(command.sortOrder()))
                .build());
        cacheGateway.evictGame(gameId);
        return assembler.toPositionDTO(position);
    }

    public List<PositionDTO> listPositions(Long gameId) {
        catalogDomainService.requireGame(gameId);
        return positionRepository.findByGameId(gameId).stream().map(assembler::toPositionDTO).toList();
    }
}
