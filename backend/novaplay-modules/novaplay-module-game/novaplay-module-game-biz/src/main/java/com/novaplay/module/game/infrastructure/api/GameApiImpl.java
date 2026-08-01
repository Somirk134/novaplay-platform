package com.novaplay.module.game.infrastructure.api;

import com.novaplay.module.game.api.GameApi;
import com.novaplay.module.game.api.dto.GameDTO;
import com.novaplay.module.game.application.assembler.GameAssembler;
import com.novaplay.module.game.domain.enums.GameStatus;
import com.novaplay.module.game.domain.repository.GameRepository;
import com.novaplay.module.game.domain.service.GameCatalogDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GameApiImpl implements GameApi {

    private final GameRepository gameRepository;
    private final GameCatalogDomainService catalogDomainService;
    private final GameAssembler assembler;

    @Override
    public Optional<GameDTO> getGame(Long gameId) {
        return gameRepository.findById(gameId)
                .map(game -> assembler.toApiGameDTO(game, catalogDomainService.categoryIdsOfGame(gameId)));
    }

    @Override
    public Optional<GameDTO> getGameByCode(String gameCode) {
        return gameRepository.findByCode(gameCode)
                .map(game -> assembler.toApiGameDTO(game, catalogDomainService.categoryIdsOfGame(game.getId())));
    }

    @Override
    public boolean isEnabled(Long gameId) {
        return gameRepository.findById(gameId)
                .map(game -> game.getStatus() == GameStatus.ENABLED)
                .orElse(false);
    }
}
