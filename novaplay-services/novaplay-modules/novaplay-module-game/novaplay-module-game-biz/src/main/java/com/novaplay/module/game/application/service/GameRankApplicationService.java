package com.novaplay.module.game.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.game.application.assembler.GameAssembler;
import com.novaplay.module.game.application.command.CreateRankCommand;
import com.novaplay.module.game.application.dto.RankDTO;
import com.novaplay.module.game.domain.enums.RankStatus;
import com.novaplay.module.game.domain.event.RankCreatedEvent;
import com.novaplay.module.game.domain.gateway.GameCacheGateway;
import com.novaplay.module.game.domain.model.GameRank;
import com.novaplay.module.game.domain.model.vo.SortOrder;
import com.novaplay.module.game.domain.repository.GameRankRepository;
import com.novaplay.module.game.domain.service.GameCatalogDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GameRankApplicationService {

    private final GameRankRepository rankRepository;
    private final GameCatalogDomainService catalogDomainService;
    private final GameAssembler assembler;
    private final DomainEventPublisher eventPublisher;
    private final GameCacheGateway cacheGateway;

    @Transactional(rollbackFor = Exception.class)
    public RankDTO createRank(Long gameId, CreateRankCommand command) {
        catalogDomainService.requireGame(gameId);
        GameRank rank = rankRepository.save(GameRank.builder()
                .gameId(gameId)
                .rankCode(command.rankCode())
                .rankName(command.rankName())
                .status(RankStatus.ENABLED)
                .sortOrder(SortOrder.of(command.sortOrder()))
                .build());
        eventPublisher.publish(new RankCreatedEvent(gameId, rank.getId(), rank.getRankCode()));
        cacheGateway.evictGame(gameId);
        return assembler.toRankDTO(rank);
    }

    public List<RankDTO> listRanks(Long gameId) {
        catalogDomainService.requireGame(gameId);
        return rankRepository.findByGameId(gameId).stream().map(assembler::toRankDTO).toList();
    }
}
