package com.novaplay.common.enums;

/**
 * Base contract for all NovaPlay business enumerations.
 */
public interface BaseEnum<T> {

    T getCode();

    String getLabel();
}
