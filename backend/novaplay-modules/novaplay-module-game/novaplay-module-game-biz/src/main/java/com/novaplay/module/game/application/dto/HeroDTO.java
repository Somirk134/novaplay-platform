package com.novaplay.module.game.application.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class HeroDTO {

    private Long heroId;
    private Long gameId;
    private String heroCode;
    private String heroName;
    private String iconUrl;
    private int sortOrder;
    private String status;
}
