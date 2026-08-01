package com.novaplay.module.studio.infrastructure.api;

import com.novaplay.module.studio.api.StudioStatisticsApi;
import com.novaplay.module.studio.api.dto.StudioStatisticsDTO;
import com.novaplay.module.studio.application.service.StudioStatisticsApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StudioStatisticsApiImpl implements StudioStatisticsApi {

    private final StudioStatisticsApplicationService statisticsApplicationService;

    @Override
    public Optional<StudioStatisticsDTO> getStatistics(Long studioId) {
        return Optional.of(statisticsApplicationService.getStatistics(studioId));
    }
}
