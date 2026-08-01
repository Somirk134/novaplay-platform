package com.novaplay.module.game.domain.model;

import com.novaplay.module.game.domain.enums.AreaStatus;
import com.novaplay.module.game.domain.model.vo.SortOrder;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Game area/server entity.
 *
 * <p>Design gap: no MySQL table in frozen schema; persisted in-memory only.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GameArea {

    private Long id;
    private Long gameId;
    private String areaCode;
    private String areaName;
    private AreaStatus status;
    private SortOrder sortOrder;
}
