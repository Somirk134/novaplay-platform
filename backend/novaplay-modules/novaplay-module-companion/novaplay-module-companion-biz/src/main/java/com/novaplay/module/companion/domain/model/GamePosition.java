package com.novaplay.module.companion.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GamePosition {
    private Long id;
    private Long companionGameId;
    private Long companionId;
    private Long gameId;
    private Long gamePositionId;
    private String positionCode;
    private String positionName;
    private boolean primary;
    private int sortOrder;

    public static GamePosition bind(Long companionGameId, Long companionId, Long gameId,
                                    Long gamePositionId, String positionCode, String positionName) {
        return GamePosition.builder()
                .companionGameId(companionGameId)
                .companionId(companionId)
                .gameId(gameId)
                .gamePositionId(gamePositionId)
                .positionCode(positionCode)
                .positionName(positionName)
                .primary(false)
                .sortOrder(0)
                .build();
    }
}
