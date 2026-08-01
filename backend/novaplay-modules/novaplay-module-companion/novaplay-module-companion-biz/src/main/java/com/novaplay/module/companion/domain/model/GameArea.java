package com.novaplay.module.companion.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GameArea {
    private Long id;
    private Long companionGameId;
    private Long companionId;
    private Long gameId;
    private Long gameAreaId;
    private String areaCode;
    private String areaName;
    private String status;

    public static GameArea bind(Long companionGameId, Long companionId, Long gameId,
                                Long gameAreaId, String areaCode, String areaName) {
        return GameArea.builder()
                .companionGameId(companionGameId)
                .companionId(companionId)
                .gameId(gameId)
                .gameAreaId(gameAreaId)
                .areaCode(areaCode)
                .areaName(areaName)
                .status("ENABLED")
                .build();
    }
}
