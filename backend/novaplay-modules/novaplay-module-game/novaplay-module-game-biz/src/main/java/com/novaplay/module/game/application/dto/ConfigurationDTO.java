package com.novaplay.module.game.application.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ConfigurationDTO {

    private Long configurationId;
    private Long gameId;
    private String configKey;
    private String configValue;
    private String maintenanceStatus;
}
