package com.novaplay.module.studio.application.service;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.studio.domain.gateway.OrderStatisticsGateway;
import com.novaplay.module.studio.domain.gateway.StudioCacheGateway;
import com.novaplay.module.studio.domain.model.Studio;
import com.novaplay.module.studio.domain.model.StudioFactory;
import com.novaplay.module.studio.domain.model.vo.StudioName;
import com.novaplay.module.studio.domain.model.vo.StudioNo;
import com.novaplay.module.studio.domain.repository.StudioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudioStatisticsApplicationServiceTest {

    @Mock private StudioRepository studioRepository;
    @Mock private OrderStatisticsGateway orderStatisticsGateway;
    @Mock private StudioCacheGateway cacheGateway;
    @Mock private CacheService cacheService;

    @InjectMocks
    private StudioStatisticsApplicationService service;

    @Test
    @DisplayName("recordOrderCompleted updates studio income")
    void recordOrderCompleted() {
        Studio studio = StudioFactory.createPending(1L, StudioNo.of("S001"), StudioName.ofNullable("测试"));
        studio.approve(java.time.LocalDateTime.now());
        Studio built = Studio.builder().id(1L).ownerId(1L).studioNo(studio.getStudioNo())
                .studioName(studio.getStudioName()).status(studio.getStatus())
                .level(1).memberCount(0).totalIncome(0L).build();
        when(studioRepository.findById(1L)).thenReturn(Optional.of(built));
        service.recordOrderCompleted(1L, 100L);
        verify(studioRepository).update(any());
        verify(cacheGateway).evictStatistics(1L);
    }

    @Test
    @DisplayName("getStatistics returns cached or built dto")
    void getStatistics() {
        when(cacheService.get(any(), any())).thenReturn(Optional.empty());
        Studio studio = StudioFactory.createPending(1L, StudioNo.of("S001"), StudioName.ofNullable("测试"));
        studio.approve(java.time.LocalDateTime.now());
        when(studioRepository.findById(1L)).thenReturn(Optional.of(
                Studio.builder().id(1L).ownerId(1L).studioNo(studio.getStudioNo())
                        .studioName(studio.getStudioName()).status(studio.getStatus())
                        .level(1).memberCount(1).totalIncome(0L).build()));
        assertThat(service.getStatistics(1L).getStudioId()).isEqualTo(1L);
    }
}
