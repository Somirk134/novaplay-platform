package com.novaplay.module.companion.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GameRank {
    private Long id;
    private Long companionGameId;
    private Long companionId;
    private Long gameId;
    private Long gameRankId;
    private String rankName;
    private String rankLevel;
    private int rankScore;
    private String rankIconUrl;
    private boolean current;
    private LocalDateTime verifiedAt;

    public static GameRank bind(Long companionGameId, Long companionId, Long gameId,
                                Long gameRankId, String rankName, int rankScore) {
        return GameRank.builder()
                .companionGameId(companionGameId)
                .companionId(companionId)
                .gameId(gameId)
                .gameRankId(gameRankId)
                .rankName(rankName)
                .rankScore(rankScore)
                .current(true)
                .build();
    }
}
