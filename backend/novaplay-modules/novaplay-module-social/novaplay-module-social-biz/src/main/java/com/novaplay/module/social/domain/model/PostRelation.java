package com.novaplay.module.social.domain.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PostRelation {
    private Long gameId;
    private Long companionId;
    private Long studioId;

    public static PostRelation of(Long gameId, Long companionId, Long studioId) {
        return PostRelation.builder().gameId(gameId).companionId(companionId).studioId(studioId).build();
    }
}
