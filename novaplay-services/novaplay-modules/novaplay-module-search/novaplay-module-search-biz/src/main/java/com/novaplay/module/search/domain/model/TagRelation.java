package com.novaplay.module.search.domain.model;

import com.novaplay.module.search.domain.enums.SearchTagSource;
import com.novaplay.module.search.domain.enums.TargetType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class TagRelation {
    private Long id;
    private Long tagId;
    private TargetType targetType;
    private Long targetId;
    private SearchTagSource tagSource;
    private int weight;
}
