package com.novaplay.module.companion.application.command;

import lombok.Data;

import java.util.List;

@Data
public class BindGameCommand {
    private Long companionId;
    private Long gameId;
    private List<AreaItem> areas;
    private List<RankItem> ranks;
    private List<HeroItem> heroes;
    private List<PositionItem> positions;

    @Data
    public static class AreaItem {
        private Long gameAreaId;
        private String areaCode;
        private String areaName;
    }

    @Data
    public static class RankItem {
        private Long gameRankId;
        private String rankName;
        private Integer rankScore;
    }

    @Data
    public static class HeroItem {
        private Long gameHeroId;
        private String heroName;
    }

    @Data
    public static class PositionItem {
        private Long gamePositionId;
        private String positionCode;
        private String positionName;
    }
}
