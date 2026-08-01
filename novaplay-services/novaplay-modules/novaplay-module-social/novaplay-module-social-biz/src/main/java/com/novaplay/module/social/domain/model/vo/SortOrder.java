package com.novaplay.module.social.domain.model.vo;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
public final class SortOrder {
    private final int value;
    private SortOrder(int value) { this.value = value; }
    public static SortOrder of(Integer value) { return new SortOrder(value == null ? 0 : value); }
}
