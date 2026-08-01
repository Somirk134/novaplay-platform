package com.novaplay.module.game.domain.model;

import com.novaplay.module.game.domain.enums.RankStatus;
import com.novaplay.module.game.domain.model.vo.SortOrder;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Game rank tier entity.
 *
 * <p>Design gap: no MySQL table in frozen schema; persisted in-memory only.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GameRank {

    private Long id;
    private Long gameId;
    private String rankCode;
    private String rankName;
    private RankStatus status;
    private SortOrder sortOrder;
}
