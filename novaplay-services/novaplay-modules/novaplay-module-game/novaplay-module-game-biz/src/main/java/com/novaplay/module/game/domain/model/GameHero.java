package com.novaplay.module.game.domain.model;

import com.novaplay.module.game.domain.enums.HeroStatus;
import com.novaplay.module.game.domain.model.vo.IconUrl;
import com.novaplay.module.game.domain.model.vo.SortOrder;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Game hero entity.
 *
 * <p>Design gap: no MySQL table in frozen schema; persisted in-memory only.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GameHero {

    private Long id;
    private Long gameId;
    private String heroCode;
    private String heroName;
    private IconUrl iconUrl;
    private HeroStatus status;
    private SortOrder sortOrder;
}
