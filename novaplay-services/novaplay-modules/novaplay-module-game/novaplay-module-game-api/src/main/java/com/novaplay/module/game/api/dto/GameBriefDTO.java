package com.novaplay.module.game.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Lightweight game card for list views.
 */
@Data
public class GameBriefDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long gameId;
    private String gameCode;
    private String gameName;
    private String iconUrl;
    private boolean hot;
    private boolean newGame;
    private int sortOrder;
    private String status;
}
