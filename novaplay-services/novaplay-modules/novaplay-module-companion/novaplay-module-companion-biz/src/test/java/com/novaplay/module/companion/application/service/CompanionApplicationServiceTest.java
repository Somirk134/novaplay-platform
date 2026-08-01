package com.novaplay.module.companion.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.id.IdService;
import com.novaplay.module.companion.application.command.ApplyCompanionCommand;
import com.novaplay.module.companion.domain.enums.ApplyStatus;
import com.novaplay.module.companion.domain.gateway.CompanionCacheGateway;
import com.novaplay.module.companion.domain.model.CompanionApply;
import com.novaplay.module.companion.domain.repository.*;
import com.novaplay.module.companion.domain.service.CompanionDomainService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompanionApplicationServiceTest {

    @Mock private CompanionRepository companionRepository;
    @Mock private CompanionApplyRepository applyRepository;
    @Mock private OnlineStatusRepository onlineStatusRepository;
    @Mock private AcceptStatusRepository acceptStatusRepository;
    @Mock private CompanionStatisticsRepository statisticsRepository;
    @Mock private CompanionDomainService companionDomainService;
    @Mock private CompanionCacheGateway cacheGateway;
    @Mock private DomainEventPublisher eventPublisher;
    @Mock private IdService idService;
    @Mock private Clock clock;

    @InjectMocks
    private CompanionApplicationService service;

    @Test
    @DisplayName("apply submits new application")
    void apply() {
        when(idService.nextIdStr()).thenReturn("12345");
        when(applyRepository.save(any())).thenAnswer(inv -> {
            CompanionApply a = inv.getArgument(0);
            return CompanionApply.builder()
                    .id(1L).userId(a.getUserId()).applyNo(a.getApplyNo())
                    .status(a.getStatus()).realNameVerified(a.isRealNameVerified())
                    .materials(new ArrayList<>()).build();
        });
        ApplyCompanionCommand cmd = new ApplyCompanionCommand();
        cmd.setUserId(100L);
        cmd.setApplyReason("想加入");
        Long applyId = service.apply(cmd);
        assertThat(applyId).isEqualTo(1L);
        verify(companionDomainService).assertCanApply(100L);
        verify(eventPublisher).publish(any());
    }
}
