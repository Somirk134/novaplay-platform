package com.novaplay.module.operation.domain.model.vo;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SortOrder {
    private final int value;

    public static SortOrder of(Integer value) {
        return SortOrder.builder().value(value == null ? 0 : value).build();
    }
}
