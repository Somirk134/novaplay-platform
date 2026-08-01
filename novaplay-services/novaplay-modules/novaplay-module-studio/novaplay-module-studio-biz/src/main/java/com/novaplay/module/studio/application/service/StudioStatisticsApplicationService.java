package com.novaplay.module.studio.application.service;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.studio.api.dto.StudioStatisticsDTO;
import com.novaplay.module.studio.application.support.StudioCacheKeys;
import com.novaplay.module.studio.domain.enums.StudioErrorCode;
import com.novaplay.module.studio.domain.gateway.OrderStatisticsGateway;
import com.novaplay.module.studio.domain.gateway.StudioCacheGateway;
import com.novaplay.module.studio.domain.model.Studio;
import com.novaplay.module.studio.domain.repository.StudioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StudioStatisticsApplicationService {

    private final StudioRepository studioRepository;
    private final OrderStatisticsGateway orderStatisticsGateway;
    private final StudioCacheGateway cacheGateway;
    private final CacheService cacheService;

    public StudioStatisticsDTO getStatistics(Long studioId) {
        String cacheKey = StudioCacheKeys.statistics(studioId);
        Optional<StudioStatisticsDTO> cached = cacheService.get(cacheKey, StudioStatisticsDTO.class);
        if (cached.isPresent()) {
            return cached.get();
        }
        Studio studio = studioRepository.findById(studioId)
                .orElseThrow(() -> new BusinessException(StudioErrorCode.STUDIO_NOT_FOUND));
        StudioStatisticsDTO dto = buildStatistics(studio);
        cacheService.set(cacheKey, dto, StudioCacheKeys.STATISTICS_TTL);
        return dto;
    }

    @Transactional(rollbackFor = Exception.class)
    public void recordOrderCompleted(Long studioId, long income) {
        Studio studio = studioRepository.findById(studioId)
                .orElseThrow(() -> new BusinessException(StudioErrorCode.STUDIO_NOT_FOUND));
        studio.recordIncome(income);
        studioRepository.update(studio);
        cacheGateway.evictStatistics(studioId);
        cacheGateway.evictDetail(studioId);
    }

    private StudioStatisticsDTO buildStatistics(Studio studio) {
        StudioStatisticsDTO dto = new StudioStatisticsDTO();
        dto.setStudioId(studio.getId());
        dto.setOrderCount(orderStatisticsGateway.getOrderCount(studio.getId()));
        dto.setTotalAmount(orderStatisticsGateway.getTotalAmount(studio.getId()));
        dto.setCompletionRate(orderStatisticsGateway.getCompletionRate(studio.getId()));
        dto.setMemberCount(studio.getMemberCount());
        dto.setOnlineCount(orderStatisticsGateway.getOnlineCount(studio.getId()));
        dto.setAvgRating(studio.getAvgRating() == null ? BigDecimal.ZERO : studio.getAvgRating());
        dto.setFavoriteCount(orderStatisticsGateway.getFavoriteCount(studio.getId()));
        dto.setFollowCount(orderStatisticsGateway.getFollowCount(studio.getId()));
        if (studio.getTotalIncome() != null && studio.getTotalIncome() > 0) {
            dto.setTotalAmount(studio.getTotalIncome());
        }
        return dto;
    }
}
