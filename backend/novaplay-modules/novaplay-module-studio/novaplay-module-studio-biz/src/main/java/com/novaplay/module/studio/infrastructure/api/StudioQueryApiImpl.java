package com.novaplay.module.studio.infrastructure.api;

import com.novaplay.module.studio.api.StudioQueryApi;
import com.novaplay.module.studio.api.dto.StudioBriefDTO;
import com.novaplay.module.studio.application.service.StudioQueryApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudioQueryApiImpl implements StudioQueryApi {

    private final StudioQueryApplicationService queryApplicationService;

    @Override
    public List<StudioBriefDTO> listHotStudios(int limit) {
        return queryApplicationService.listHotStudios(limit);
    }

    @Override
    public List<StudioBriefDTO> listRecommendedStudios(int limit) {
        return queryApplicationService.listRecommendedStudios(limit);
    }
}
