package com.novaplay.module.game.application.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GameBriefDTO {

    private Long gameId;
    private String gameCode;
    private String gameName;
    private String iconUrl;
    private String coverUrl;
    private int companionCount;
    private long avgPrice;
    private boolean hot;
    private boolean newGame;
    private int sortOrder;
    private String status;
    private Long currentVersionId;
}
