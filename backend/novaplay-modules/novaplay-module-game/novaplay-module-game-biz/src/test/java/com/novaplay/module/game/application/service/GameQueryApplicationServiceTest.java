package com.novaplay.module.game.application.service;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.game.application.assembler.GameAssembler;
import com.novaplay.module.game.application.dto.GameBriefDTO;
import com.novaplay.module.game.application.dto.GameDetailDTO;
import com.novaplay.module.game.application.query.GameListQuery;
import com.novaplay.module.game.domain.enums.GameStatus;
import com.novaplay.module.game.domain.model.Game;
import com.novaplay.module.game.domain.model.GameFactory;
import com.novaplay.module.game.domain.model.vo.GameCode;
import com.novaplay.module.game.domain.model.vo.GameName;
import com.novaplay.module.game.domain.repository.GameAreaRepository;
import com.novaplay.module.game.domain.repository.GameCategoryRelRepository;
import com.novaplay.module.game.domain.repository.GameCategoryRepository;
import com.novaplay.module.game.domain.repository.GameConfigurationRepository;
import com.novaplay.module.game.domain.repository.GameHeroRepository;
import com.novaplay.module.game.domain.repository.GamePositionRepository;
import com.novaplay.module.game.domain.repository.GameRankRepository;
import com.novaplay.module.game.domain.repository.GameRepository;
import com.novaplay.module.game.domain.repository.GameTagRepository;
import com.novaplay.module.game.domain.repository.GameVersionRepository;
import com.novaplay.module.game.domain.service.GameCatalogDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameQueryApplicationServiceTest {

    @Mock private GameRepository gameRepository;
    @Mock private GameCategoryRelRepository categoryRelRepository;
    @Mock private GameCategoryRepository categoryRepository;
    @Mock private GameAreaRepository areaRepository;
    @Mock private GameRankRepository rankRepository;
    @Mock private GameHeroRepository heroRepository;
    @Mock private GamePositionRepository positionRepository;
    @Mock private GameTagRepository tagRepository;
    @Mock private GameVersionRepository versionRepository;
    @Mock private GameConfigurationRepository configurationRepository;
    @Mock private CacheService cacheService;

    private GameQueryApplicationService service;

    @BeforeEach
    void setUp() {
        GameCatalogDomainService catalogService =
                new GameCatalogDomainService(gameRepository, categoryRepository, categoryRelRepository);
        service = new GameQueryApplicationService(
                gameRepository, categoryRelRepository, catalogService,
                areaRepository, rankRepository, heroRepository, positionRepository,
                tagRepository, versionRepository, configurationRepository,
                new GameAssembler(), cacheService);
    }

    private Game enabledGame() {
        return Game.builder()
                .id(1L)
                .gameCode(GameCode.of("lol"))
                .gameName(GameName.of("英雄联盟"))
                .sortOrder(GameFactory.create(GameCode.of("lol"), GameName.of("x")).getSortOrder())
                .status(GameStatus.ENABLED)
                .companionCount(0)
                .avgPrice(0L)
                .hot(false)
                .newGame(false)
                .build();
    }

    @Test
    @DisplayName("listGames returns enabled games")
    void listGames() {
        when(gameRepository.findByStatus(GameStatus.ENABLED)).thenReturn(List.of(enabledGame()));
        List<GameBriefDTO> list = service.listGames(new GameListQuery());
        assertThat(list).hasSize(1);
        assertThat(list.get(0).getGameCode()).isEqualTo("lol");
    }

    @Test
    @DisplayName("getGameDetail rejects non-enabled games")
    void getGameDetail_notEnabled() {
        Game draft = GameFactory.create(GameCode.of("draft"), GameName.of("草稿"));
        when(cacheService.get(any(), eq(GameDetailDTO.class))).thenReturn(Optional.empty());
        when(gameRepository.findById(1L)).thenReturn(Optional.of(draft));
        assertThrows(BusinessException.class, () -> service.getGameDetail(1L));
    }
}
