package com.novaplay.module.game.infrastructure.persistence.repository;

import com.novaplay.module.game.domain.enums.GameStatus;
import com.novaplay.module.game.domain.model.Game;
import com.novaplay.module.game.domain.model.GameFactory;
import com.novaplay.module.game.domain.model.vo.GameCode;
import com.novaplay.module.game.domain.model.vo.GameName;
import com.novaplay.module.game.infrastructure.persistence.dataobject.GameGameDO;
import com.novaplay.module.game.infrastructure.persistence.mapper.GameGameMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameRepositoryImplTest {

    @Mock
    private GameGameMapper gameMapper;

    @InjectMocks
    private GameRepositoryImpl repository;

    private GameGameDO fullRow() {
        GameGameDO d = new GameGameDO();
        d.setId(1L);
        d.setGameCode("lol");
        d.setGameName("英雄联盟");
        d.setStatus("ENABLED");
        d.setIsHot(true);
        d.setIsNew(false);
        d.setCompanionCount(100);
        d.setAvgPrice(5000L);
        d.setSortOrder(1);
        return d;
    }

    @Test
    @DisplayName("findById maps domain aggregate")
    void findById() {
        when(gameMapper.selectById(1L)).thenReturn(fullRow());
        Optional<Game> found = repository.findById(1L);
        assertThat(found).isPresent();
        assertThat(found.get().getStatus()).isEqualTo(GameStatus.ENABLED);
        assertThat(found.get().getGameName().value()).isEqualTo("英雄联盟");
    }

    @Test
    @DisplayName("update projects aggregate to DO")
    void update() {
        Game game = GameFactory.create(GameCode.of("lol"), GameName.of("英雄联盟"));
        game.publish();
        Game built = Game.builder()
                .id(1L)
                .gameCode(game.getGameCode())
                .gameName(game.getGameName())
                .sortOrder(game.getSortOrder())
                .status(game.getStatus())
                .companionCount(0)
                .avgPrice(0L)
                .hot(false)
                .newGame(false)
                .build();
        repository.update(built);
        ArgumentCaptor<GameGameDO> captor = ArgumentCaptor.forClass(GameGameDO.class);
        verify(gameMapper).updateById(captor.capture());
        assertThat(captor.getValue().getGameCode()).isEqualTo("lol");
        assertThat(captor.getValue().getStatus()).isEqualTo("ENABLED");
    }
}
