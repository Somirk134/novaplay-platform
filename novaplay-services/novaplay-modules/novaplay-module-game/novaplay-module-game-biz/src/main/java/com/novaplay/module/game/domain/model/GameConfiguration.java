package com.novaplay.module.game.domain.model;

import com.novaplay.module.game.domain.enums.MaintenanceStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Per-game configuration entity.
 *
 * <p>Design gap: no MySQL table in frozen schema; persisted in-memory only.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GameConfiguration {

    private Long id;
    private Long gameId;
    private String configKey;
    private String configValue;
    private MaintenanceStatus maintenanceStatus;
}
