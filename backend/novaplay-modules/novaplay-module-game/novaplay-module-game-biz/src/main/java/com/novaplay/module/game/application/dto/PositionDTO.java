package com.novaplay.module.game.application.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PositionDTO {

    private Long positionId;
    private Long gameId;
    private String positionCode;
    private String positionName;
    private int sortOrder;
    private String status;
}
