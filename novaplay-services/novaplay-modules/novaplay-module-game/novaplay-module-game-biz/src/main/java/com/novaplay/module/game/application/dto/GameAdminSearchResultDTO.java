package com.novaplay.module.game.application.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/** 管理端游戏分页结果。 */
@Data
@Builder
public class GameAdminSearchResultDTO {

    private long total;
    private List<GameBriefDTO> items;
}
