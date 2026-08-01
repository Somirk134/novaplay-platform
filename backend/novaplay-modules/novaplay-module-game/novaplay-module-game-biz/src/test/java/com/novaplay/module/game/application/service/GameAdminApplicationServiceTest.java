package com.novaplay.module.game.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.game.application.assembler.GameAssembler;
import com.novaplay.module.game.application.command.CreateGameCommand;
import com.novaplay.module.game.domain.enums.GameErrorCode;
import com.novaplay.module.game.domain.enums.GameStatus;
import com.novaplay.module.game.domain.gateway.GameCacheGateway;
import com.novaplay.module.game.domain.model.Game;
import com.novaplay.module.game.domain.model.vo.GameCode;
import com.novaplay.module.game.domain.model.vo.GameName;
import com.novaplay.module.game.domain.repository.GameCategoryRepository;
import com.novaplay.module.game.domain.repository.GameRepository;
import com.novaplay.module.game.domain.service.GameCatalogDomainService;
import com.novaplay.module.game.domain.service.GameVersionDomainService;
import com.novaplay.module.game.domain.repository.GameCategoryRelRepository;
import com.novaplay.module.game.domain.repository.GameVersionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameAdminApplicationServiceTest {

    @Mock private GameRepository gameRepository;
    @Mock private GameCategoryRepository categoryRepository;
    @Mock private GameCategoryRelRepository categoryRelRepository;
    @Mock private GameVersionRepository versionRepository;
    @Mock private GameCacheGateway cacheGateway;
    @Mock private DomainEventPublisher eventPublisher;

    private GameAdminApplicationService service;

    @BeforeEach
    void setUp() {
        GameCatalogDomainService catalogService =
                new GameCatalogDomainService(gameRepository, categoryRepository, categoryRelRepository);
        GameVersionDomainService versionDomainService =
                new GameVersionDomainService(gameRepository, versionRepository);
        service = new GameAdminApplicationService(
                gameRepository, categoryRepository, catalogService, versionDomainService,
                cacheGateway, eventPublisher, new GameAssembler());
    }

    @Test
    @DisplayName("createGame rejects duplicate code")
    void createGame_duplicate() {
        when(gameRepository.existsByCode("lol")).thenReturn(true);
        assertThrows(BusinessException.class, () ->
                service.createGame(new CreateGameCommand("lol", "英雄联盟")));
    }

    @Test
    @DisplayName("enableGame updates status and evicts cache")
    void enableGame() {
        Game game = Game.builder()
                .id(1L)
                .gameCode(GameCode.of("lol"))
                .gameName(GameName.of("英雄联盟"))
                .status(GameStatus.DISABLED)
                .sortOrder(com.novaplay.module.game.domain.model.vo.SortOrder.zero())
                .companionCount(0)
                .avgPrice(0L)
                .hot(false)
                .newGame(false)
                .build();
        when(gameRepository.findById(1L)).thenReturn(Optional.of(game));
        service.enableGame(1L);
        verify(gameRepository).update(any(Game.class));
        verify(cacheGateway).evictGame(1L);
        assertThat(game.getStatus()).isEqualTo(GameStatus.ENABLED);
    }

    @Test
    @DisplayName("requireGame throws when missing")
    void requireGame_missing() {
        when(gameRepository.findById(99L)).thenReturn(Optional.empty());
        BusinessException ex = assertThrows(BusinessException.class, () -> service.enableGame(99L));
        assertThat(ex.getCode()).isEqualTo(GameErrorCode.GAME_NOT_FOUND.getCode());
    }
}
