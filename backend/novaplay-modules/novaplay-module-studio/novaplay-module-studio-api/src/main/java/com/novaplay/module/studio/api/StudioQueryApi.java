package com.novaplay.module.studio.api;

import com.novaplay.module.studio.api.dto.StudioBriefDTO;

import java.util.List;

public interface StudioQueryApi {

    List<StudioBriefDTO> listHotStudios(int limit);

    List<StudioBriefDTO> listRecommendedStudios(int limit);
}
