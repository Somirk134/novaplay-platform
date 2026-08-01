package com.novaplay.module.game.domain.model.vo;

import com.novaplay.common.exception.ParameterException;

/**
 * Non-negative sort order for catalog display.
 */
public record SortOrder(int value) {

  public SortOrder {
    if (value < 0) {
      throw new ParameterException("排序值不能为负数");
    }
  }

  public static SortOrder of(int value) {
    return new SortOrder(value);
  }

  public static SortOrder zero() {
    return new SortOrder(0);
  }
}
