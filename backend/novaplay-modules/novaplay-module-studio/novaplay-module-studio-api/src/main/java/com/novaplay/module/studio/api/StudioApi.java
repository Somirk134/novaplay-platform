package com.novaplay.module.studio.api;

import com.novaplay.module.studio.api.dto.StudioDTO;

import java.util.Optional;

public interface StudioApi {

    Optional<StudioDTO> getStudio(Long studioId);

    boolean isActive(Long studioId);
}
