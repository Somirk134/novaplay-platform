package com.novaplay.module.game.domain.model;

import com.novaplay.module.game.domain.enums.TagStatus;
import com.novaplay.module.game.domain.model.vo.SortOrder;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Game tag entity.
 *
 * <p>Design gap: no MySQL table in frozen schema; persisted in-memory only.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GameTag {

    private Long id;
    private Long gameId;
    private String tagCode;
    private String tagName;
    private TagStatus status;
    private SortOrder sortOrder;
}
