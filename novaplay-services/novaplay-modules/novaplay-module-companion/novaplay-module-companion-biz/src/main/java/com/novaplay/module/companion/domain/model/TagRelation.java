package com.novaplay.module.companion.domain.model;

import com.novaplay.module.companion.domain.enums.TagTargetType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class TagRelation {
    private Long id;
    private TagTargetType targetType;
    private Long targetId;
    private Long tagId;
    private Long companionId;
    private String source;

    public static TagRelation bind(TagTargetType targetType, Long targetId, Long tagId, Long companionId) {
        return TagRelation.builder()
                .targetType(targetType)
                .targetId(targetId)
                .tagId(tagId)
                .companionId(companionId)
                .source("MANUAL")
                .build();
    }
}
