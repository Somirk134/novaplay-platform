package com.novaplay.module.companion.application.service;

import com.novaplay.module.companion.domain.model.CompanionStatistics;
import com.novaplay.module.companion.domain.repository.CompanionRepository;
import com.novaplay.module.companion.domain.repository.CompanionStatisticsRepository;
import com.novaplay.module.companion.domain.gateway.CompanionCacheGateway;
import com.novaplay.module.companion.domain.model.Companion;
import com.novaplay.module.companion.domain.model.CompanionFactory;
import com.novaplay.module.companion.domain.model.vo.CompanionNo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompanionStatisticsApplicationServiceTest {

    @Mock private CompanionRepository companionRepository;
    @Mock private CompanionStatisticsRepository statisticsRepository;
    @Mock private CompanionCacheGateway cacheGateway;

    @InjectMocks
    private CompanionStatisticsApplicationService service;

    @Test
    @DisplayName("recordReview updates average rating")
    void recordReview() {
        Companion companion = CompanionFactory.createPending(1L, CompanionNo.of("C001"));
        companion.approve(LocalDateTime.now());
        when(companionRepository.findById(1L)).thenReturn(Optional.of(companion));
        CompanionStatistics stats = CompanionStatistics.empty(1L);
        when(statisticsRepository.findByCompanionId(1L)).thenReturn(Optional.of(stats));

        service.recordReview(1L, new BigDecimal("4.0"));

        assertThat(stats.getReviewCount()).isEqualTo(1);
        assertThat(stats.getAvgRating()).isEqualByComparingTo("4.00");
        verify(statisticsRepository).update(stats);
        verify(cacheGateway).evictStatistics(1L);
    }
}
