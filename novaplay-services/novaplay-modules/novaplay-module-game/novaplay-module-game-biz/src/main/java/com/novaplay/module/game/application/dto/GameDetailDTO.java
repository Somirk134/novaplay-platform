package com.novaplay.module.game.application.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class GameDetailDTO {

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
    private String status;
    private Long currentVersionId;
    private List<Long> categoryIds;
}
