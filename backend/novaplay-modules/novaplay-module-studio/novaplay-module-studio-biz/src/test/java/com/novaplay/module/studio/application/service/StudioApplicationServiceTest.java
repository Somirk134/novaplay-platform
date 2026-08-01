package com.novaplay.module.studio.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.id.IdService;
import com.novaplay.module.studio.application.command.ApplyStudioCommand;
import com.novaplay.module.studio.domain.enums.ApplyStatus;
import com.novaplay.module.studio.domain.gateway.CompanionGateway;
import com.novaplay.module.studio.domain.gateway.StudioCacheGateway;
import com.novaplay.module.studio.domain.model.StudioApply;
import com.novaplay.module.studio.domain.repository.StudioApplyRepository;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudioApplicationServiceTest {

    @Mock private StudioRepository studioRepository;
    @Mock private StudioApplyRepository applyRepository;
    @Mock private StudioMemberRepository memberRepository;
    @Mock private StudioDomainService studioDomainService;
    @Mock private CompanionGateway companionGateway;
    @Mock private StudioCacheGateway cacheGateway;
    @Mock private DomainEventPublisher eventPublisher;
    @Mock private IdService idService;
    @Mock private Clock clock;

    @InjectMocks
    private StudioApplicationService service;

    @Test
    @DisplayName("apply submits new application")
    void apply() {
        when(idService.nextIdStr()).thenReturn("12345");
        when(applyRepository.save(any())).thenAnswer(inv -> {
            StudioApply a = inv.getArgument(0);
            return StudioApply.builder()
                    .id(1L).userId(a.getUserId()).applyNo(a.getApplyNo())
                    .studioName(a.getStudioName()).applyReason(a.getApplyReason())
                    .status(a.getStatus()).build();
        });
        ApplyStudioCommand cmd = new ApplyStudioCommand();
        cmd.setUserId(100L);
        cmd.setStudioName("测试工作室");
        cmd.setApplyReason("想开通");
        Long applyId = service.apply(cmd);
        assertThat(applyId).isEqualTo(1L);
        verify(studioDomainService).assertCanApply(100L);
    }
}
