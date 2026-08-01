package com.novaplay.module.game.infrastructure.api;

import com.novaplay.module.game.api.RankApi;
import com.novaplay.module.game.api.dto.RankDTO;
import com.novaplay.module.game.application.assembler.GameAssembler;
import com.novaplay.module.game.domain.repository.GameRankRepository;
import com.novaplay.module.game.domain.service.GameCatalogDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RankApiImpl implements RankApi {

    private final GameRankRepository rankRepository;
    private final GameCatalogDomainService catalogDomainService;
    private final GameAssembler assembler;

    @Override
    public List<RankDTO> listRanks(Long gameId) {
        catalogDomainService.requireGame(gameId);
        return rankRepository.findByGameId(gameId).stream()
                .map(assembler::toApiRankDTO)
                .toList();
    }
}
