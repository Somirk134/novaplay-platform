package com.novaplay.module.game.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class RankCreatedEvent extends AbstractDomainEvent {

    private final Long gameId;
    private final Long rankId;
    private final String rankCode;

    public RankCreatedEvent(Long gameId, Long rankId, String rankCode) {
        this.gameId = gameId;
        this.rankId = rankId;
        this.rankCode = rankCode;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(rankId);
    }

    @Override
    public String getAggregateType() {
        return "GameRank";
    }
}
