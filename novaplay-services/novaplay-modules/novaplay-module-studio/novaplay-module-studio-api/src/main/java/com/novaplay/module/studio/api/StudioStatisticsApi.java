package com.novaplay.module.studio.api;

import com.novaplay.module.studio.api.dto.StudioStatisticsDTO;

import java.util.Optional;

public interface StudioStatisticsApi {

    Optional<StudioStatisticsDTO> getStatistics(Long studioId);
}
