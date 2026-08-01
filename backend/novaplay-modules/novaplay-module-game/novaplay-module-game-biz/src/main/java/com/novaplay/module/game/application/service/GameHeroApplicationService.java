package com.novaplay.module.game.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.game.application.assembler.GameAssembler;
import com.novaplay.module.game.application.command.CreateHeroCommand;
import com.novaplay.module.game.application.dto.HeroDTO;
import com.novaplay.module.game.domain.enums.HeroStatus;
import com.novaplay.module.game.domain.event.HeroCreatedEvent;
import com.novaplay.module.game.domain.gateway.GameCacheGateway;
import com.novaplay.module.game.domain.model.GameHero;
import com.novaplay.module.game.domain.model.vo.IconUrl;
import com.novaplay.module.game.domain.model.vo.SortOrder;
import com.novaplay.module.game.domain.repository.GameHeroRepository;
import com.novaplay.module.game.domain.service.GameCatalogDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GameHeroApplicationService {

    private final GameHeroRepository heroRepository;
    private final GameCatalogDomainService catalogDomainService;
    private final GameAssembler assembler;
    private final DomainEventPublisher eventPublisher;
    private final GameCacheGateway cacheGateway;

    @Transactional(rollbackFor = Exception.class)
    public HeroDTO createHero(Long gameId, CreateHeroCommand command) {
        catalogDomainService.requireGame(gameId);
        GameHero hero = heroRepository.save(GameHero.builder()
                .gameId(gameId)
                .heroCode(command.heroCode())
                .heroName(command.heroName())
                .iconUrl(IconUrl.ofNullable(command.iconUrl()))
                .status(HeroStatus.ENABLED)
                .sortOrder(SortOrder.of(command.sortOrder()))
                .build());
        eventPublisher.publish(new HeroCreatedEvent(gameId, hero.getId(), hero.getHeroCode()));
        cacheGateway.evictGame(gameId);
        return assembler.toHeroDTO(hero);
    }

    public List<HeroDTO> listHeroes(Long gameId) {
        catalogDomainService.requireGame(gameId);
        return heroRepository.findByGameId(gameId).stream().map(assembler::toHeroDTO).toList();
    }
}
