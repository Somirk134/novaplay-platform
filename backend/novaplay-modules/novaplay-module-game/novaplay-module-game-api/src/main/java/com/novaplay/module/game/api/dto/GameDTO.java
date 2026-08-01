package com.novaplay.module.game.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * Published game snapshot exposed to other domains.
 */
@Data
public class GameDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long gameId;
    private String gameCode;
    private String gameName;
    private String iconUrl;
    private String coverUrl;
    private String description;
    private boolean hot;
    private boolean newGame;
    private int companionCount;
    private long avgPrice;
    private int sortOrder;
    /** DRAFT / ENABLED / DISABLED / OFFLINE */
    private String status;
    private List<Long> categoryIds;
}
