package com.novaplay.module.companion.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.id.IdService;
import com.novaplay.module.companion.application.command.BindGameCommand;
import com.novaplay.module.companion.domain.enums.GameBindStatus;
import com.novaplay.module.companion.domain.gateway.CompanionCacheGateway;
import com.novaplay.module.companion.domain.model.Companion;
import com.novaplay.module.companion.domain.model.CompanionFactory;
import com.novaplay.module.companion.domain.model.CompanionGame;
import com.novaplay.module.companion.domain.model.vo.CompanionNo;
import com.novaplay.module.companion.domain.repository.CompanionGameRepository;
import com.novaplay.module.companion.domain.repository.CompanionRepository;
import com.novaplay.module.companion.domain.service.CompanionDomainService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompanionGameApplicationServiceTest {

    @Mock private CompanionRepository companionRepository;
    @Mock private CompanionGameRepository gameRepository;
    @Mock private CompanionDomainService companionDomainService;
    @Mock private CompanionCacheGateway cacheGateway;
    @Mock private DomainEventPublisher eventPublisher;

    @InjectMocks
    private CompanionGameApplicationService service;

    @Test
    @DisplayName("bindGame creates game binding")
    void bindGame() {
        Companion companion = CompanionFactory.createPending(1L, CompanionNo.of("C001"));
        companion.approve(LocalDateTime.now());
        when(companionRepository.findById(1L)).thenReturn(Optional.of(companion));
        when(gameRepository.findByCompanionIdAndGameId(1L, 10L)).thenReturn(Optional.empty());
        when(companionDomainService.assertGameBindable(companion, 10L))
                .thenReturn(CompanionGame.bind(1L, 10L, "lol", "英雄联盟"));
        when(gameRepository.save(any())).thenAnswer(inv -> {
            CompanionGame g = inv.getArgument(0);
            return CompanionGame.builder()
                    .id(100L).companionId(g.getCompanionId()).gameId(g.getGameId())
                    .gameCode(g.getGameCode()).gameName(g.getGameName())
                    .status(GameBindStatus.PENDING).primary(false).serviceCount(0).build();
        });

        BindGameCommand cmd = new BindGameCommand();
        cmd.setCompanionId(1L);
        cmd.setGameId(10L);
        Long id = service.bindGame(cmd);

        assertThat(id).isEqualTo(100L);
        verify(cacheGateway).evictGame(1L);
        verify(eventPublisher).publish(any());
    }
}
