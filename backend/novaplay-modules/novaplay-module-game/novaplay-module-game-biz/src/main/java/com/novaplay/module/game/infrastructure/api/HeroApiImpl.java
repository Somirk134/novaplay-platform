package com.novaplay.module.game.infrastructure.api;

import com.novaplay.module.game.api.HeroApi;
import com.novaplay.module.game.api.dto.HeroDTO;
import com.novaplay.module.game.application.assembler.GameAssembler;
import com.novaplay.module.game.domain.repository.GameHeroRepository;
import com.novaplay.module.game.domain.service.GameCatalogDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HeroApiImpl implements HeroApi {

    private final GameHeroRepository heroRepository;
    private final GameCatalogDomainService catalogDomainService;
    private final GameAssembler assembler;

    @Override
    public List<HeroDTO> listHeroes(Long gameId) {
        catalogDomainService.requireGame(gameId);
        return heroRepository.findByGameId(gameId).stream()
                .map(assembler::toApiHeroDTO)
                .toList();
    }
}
