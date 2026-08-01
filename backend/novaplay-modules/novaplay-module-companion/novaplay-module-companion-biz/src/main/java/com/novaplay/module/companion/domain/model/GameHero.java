package com.novaplay.module.companion.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GameHero {
    private Long id;
    private Long companionGameId;
    private Long companionId;
    private Long gameId;
    private Long gameHeroId;
    private String heroName;
    private String heroIconUrl;
    private int proficiency;
    private boolean primary;
    private int sortOrder;

    public static GameHero bind(Long companionGameId, Long companionId, Long gameId,
                                Long gameHeroId, String heroName) {
        return GameHero.builder()
                .companionGameId(companionGameId)
                .companionId(companionId)
                .gameId(gameId)
                .gameHeroId(gameHeroId)
                .heroName(heroName)
                .proficiency(3)
                .primary(false)
                .sortOrder(0)
                .build();
    }
}
