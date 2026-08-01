package com.novaplay.module.game.application.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RankDTO {

    private Long rankId;
    private Long gameId;
    private String rankCode;
    private String rankName;
    private int sortOrder;
    private String status;
}
