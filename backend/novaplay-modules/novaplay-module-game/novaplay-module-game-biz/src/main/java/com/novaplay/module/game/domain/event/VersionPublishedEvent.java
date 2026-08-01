package com.novaplay.module.game.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class VersionPublishedEvent extends AbstractDomainEvent {

    private final Long gameId;
    private final Long versionId;
    private final String versionCode;

    public VersionPublishedEvent(Long gameId, Long versionId, String versionCode) {
        this.gameId = gameId;
        this.versionId = versionId;
        this.versionCode = versionCode;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(versionId);
    }

    @Override
    public String getAggregateType() {
        return "GameVersion";
    }
}
