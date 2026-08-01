package com.novaplay.module.game.infrastructure.api;

import com.novaplay.module.game.api.GameQueryApi;
import com.novaplay.module.game.api.dto.GameBriefDTO;
import com.novaplay.module.game.application.assembler.GameAssembler;
import com.novaplay.module.game.domain.repository.GameCategoryRelRepository;
import com.novaplay.module.game.domain.service.GameCatalogDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GameQueryApiImpl implements GameQueryApi {

    private final GameCatalogDomainService catalogDomainService;
    private final GameCategoryRelRepository categoryRelRepository;
    private final GameAssembler assembler;

    @Override
    public List<GameBriefDTO> listEnabledGames() {
        return catalogDomainService.listEnabledGames().stream()
                .map(assembler::toApiBriefDTO)
                .toList();
    }

    @Override
    public List<GameBriefDTO> listEnabledGamesByCategory(Long categoryId) {
        List<Long> gameIds = categoryRelRepository.findByCategoryId(categoryId).stream()
                .map(rel -> rel.getGameId())
                .toList();
        return catalogDomainService.listEnabledGames().stream()
                .filter(g -> gameIds.contains(g.getId()))
                .map(assembler::toApiBriefDTO)
                .toList();
    }
}
