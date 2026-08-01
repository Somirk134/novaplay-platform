package com.novaplay.common.util;

import cn.hutool.core.bean.BeanUtil;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Bean copy utilities. Thin, opinionated facade over Hutool so callers
 * never depend on a specific copy library directly.
 */
public final class BeanUtils {

    private BeanUtils() {
    }

    public static <T> T copy(Object source, Class<T> targetType) {
        if (source == null) {
            return null;
        }
        return BeanUtil.copyProperties(source, targetType);
    }

    public static <S, T> List<T> copyList(List<S> sources, Class<T> targetType) {
        if (sources == null || sources.isEmpty()) {
            return Collections.emptyList();
        }
        return sources.stream()
                .map(source -> copy(source, targetType))
                .collect(Collectors.toList());
    }
}
