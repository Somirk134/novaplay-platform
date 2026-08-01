package com.novaplay.module.studio.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.studio.application.command.JoinMemberCommand;
import com.novaplay.module.studio.domain.enums.MemberRole;
import com.novaplay.module.studio.domain.enums.StudioStatus;
import com.novaplay.module.studio.domain.gateway.CompanionGateway;
import com.novaplay.module.studio.domain.gateway.StudioCacheGateway;
import com.novaplay.module.studio.domain.model.Studio;
import com.novaplay.module.studio.domain.model.StudioMember;
import com.novaplay.module.studio.domain.model.vo.StudioName;
import com.novaplay.module.studio.domain.model.vo.StudioNo;
import com.novaplay.module.studio.domain.repository.StudioMemberRepository;
import com.novaplay.module.studio.domain.repository.StudioRepository;
import com.novaplay.module.studio.domain.service.StudioDomainService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudioMemberApplicationServiceTest {

    @Mock private StudioRepository studioRepository;
    @Mock private StudioMemberRepository memberRepository;
    @Mock private StudioDomainService studioDomainService;
    @Mock private CompanionGateway companionGateway;
    @Mock private StudioCacheGateway cacheGateway;
    @Mock private DomainEventPublisher eventPublisher;
    @Mock private Clock clock;

    @InjectMocks
    private StudioMemberApplicationService service;

    @Test
    @DisplayName("join adds member and publishes event")
    void join() {
        when(clock.instant()).thenReturn(Instant.parse("2026-08-01T00:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneId.of("UTC"));
        Studio studio = Studio.builder()
                .id(1L).ownerId(10L).studioNo(StudioNo.of("S1001"))
                .studioName(new StudioName("测试工作室")).status(StudioStatus.ACTIVE)
                .memberCount(1).level(1).build();
        when(studioRepository.findById(1L)).thenReturn(Optional.of(studio));
        when(companionGateway.getUserId(200L)).thenReturn(20L);
        when(memberRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        JoinMemberCommand cmd = new JoinMemberCommand();
        cmd.setStudioId(1L);
        cmd.setCompanionId(200L);
        cmd.setShareRatio(10);
        service.join(cmd);

        verify(studioDomainService).assertCompanionJoinable(200L);
        verify(memberRepository).save(any(StudioMember.class));
        verify(eventPublisher).publish(any());
        verify(cacheGateway).evictMember(1L);
    }
}
