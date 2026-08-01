package com.novaplay.module.game.application.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AreaDTO {

    private Long areaId;
    private Long gameId;
    private String areaCode;
    private String areaName;
    private int sortOrder;
    private String status;
}
