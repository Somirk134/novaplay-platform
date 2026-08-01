package com.novaplay.module.game.domain.model;

import com.novaplay.module.game.domain.enums.PositionStatus;
import com.novaplay.module.game.domain.model.vo.SortOrder;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Game position entity (e.g. top/mid/jungle).
 *
 * <p>Design gap: no MySQL table in frozen schema; persisted in-memory only.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GamePosition {

    private Long id;
    private Long gameId;
    private String positionCode;
    private String positionName;
    private PositionStatus status;
    private SortOrder sortOrder;
}
