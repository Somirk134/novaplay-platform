package com.novaplay.module.companion.infrastructure.persistence.repository;

import com.novaplay.module.companion.domain.enums.GameBindStatus;
import com.novaplay.module.companion.domain.model.CompanionGame;
import com.novaplay.module.companion.domain.model.GameArea;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionGameAreaDO;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionGameDO;
import com.novaplay.module.companion.infrastructure.persistence.mapper.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompanionGameRepositoryImplTest {

    @Mock private CompanionGameMapper gameMapper;
    @Mock private CompanionGameAreaMapper areaMapper;
    @Mock private CompanionRankMapper rankMapper;
    @Mock private CompanionHeroMapper heroMapper;
    @Mock private CompanionPositionMapper positionMapper;
    @Mock private CompanionSkillMapper skillMapper;

    @InjectMocks
    private CompanionGameRepositoryImpl repository;

    @Test
    @DisplayName("findById loads child areas")
    void findById() {
        CompanionGameDO row = new CompanionGameDO();
        row.setId(1L);
        row.setCompanionId(10L);
        row.setGameId(100L);
        row.setGameCode("lol");
        row.setGameName("英雄联盟");
        row.setStatus(GameBindStatus.PENDING.name());
        row.setIsPrimary(false);
        row.setServiceCount(0);

        CompanionGameAreaDO area = new CompanionGameAreaDO();
        area.setId(2L);
        area.setCompanionGameId(1L);
        area.setCompanionId(10L);
        area.setGameId(100L);
        area.setGameAreaId(200L);
        area.setAreaCode("wx");
        area.setAreaName("微信区");
        area.setStatus("ENABLED");

        when(gameMapper.selectById(1L)).thenReturn(row);
        when(areaMapper.selectList(any())).thenReturn(List.of(area));
        when(rankMapper.selectList(any())).thenReturn(List.of());
        when(heroMapper.selectList(any())).thenReturn(List.of());
        when(positionMapper.selectList(any())).thenReturn(List.of());
        when(skillMapper.selectOne(any())).thenReturn(null);

        Optional<CompanionGame> found = repository.findById(1L);
        assertThat(found).isPresent();
        assertThat(found.get().areas()).hasSize(1);
        assertThat(found.get().areas().get(0).getAreaName()).isEqualTo("微信区");
    }

    @Test
    @DisplayName("save inserts game and children")
    void save() {
        CompanionGame game = CompanionGame.bind(10L, 100L, "lol", "英雄联盟");
        game.bindArea(GameArea.bind(null, 10L, 100L, 200L, "wx", "微信区"));

        when(gameMapper.insert(any(CompanionGameDO.class))).thenAnswer(inv -> {
            CompanionGameDO d = inv.getArgument(0);
            d.setId(1L);
            return 1;
        });
        when(gameMapper.selectById(1L)).thenAnswer(inv -> {
            CompanionGameDO d = new CompanionGameDO();
            d.setId(1L);
            d.setCompanionId(10L);
            d.setGameId(100L);
            d.setGameCode("lol");
            d.setGameName("英雄联盟");
            d.setStatus(GameBindStatus.PENDING.name());
            d.setIsPrimary(false);
            d.setServiceCount(0);
            return d;
        });
        when(areaMapper.selectList(any())).thenReturn(List.of());
        when(rankMapper.selectList(any())).thenReturn(List.of());
        when(heroMapper.selectList(any())).thenReturn(List.of());
        when(positionMapper.selectList(any())).thenReturn(List.of());
        when(skillMapper.selectOne(any())).thenReturn(null);

        CompanionGame saved = repository.save(game);
        assertThat(saved.getId()).isEqualTo(1L);
        verify(areaMapper).insert(any(CompanionGameAreaDO.class));
    }
}
