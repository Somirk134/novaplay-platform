package com.novaplay.framework.mybatis.support;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novaplay.common.pojo.PageQuery;
import com.novaplay.common.pojo.PageResult;

import java.util.List;
import java.util.function.Function;

/**
 * Conversions between MyBatis Plus pagination and the unified
 * {@link PageQuery}/{@link PageResult} contract.
 */
public final class PageUtils {

    private PageUtils() {
    }

    public static <T> Page<T> toPage(PageQuery query) {
        return new Page<>(query.getPageNum(), query.getPageSize());
    }

    public static <T> PageResult<T> toResult(IPage<T> page) {
        return PageResult.of(page.getRecords(), page.getTotal(),
                (int) page.getCurrent(), (int) page.getSize());
    }

    public static <T, R> PageResult<R> toResult(IPage<T> page, Function<T, R> mapper) {
        List<R> records = page.getRecords().stream().map(mapper).toList();
        return PageResult.of(records, page.getTotal(),
                (int) page.getCurrent(), (int) page.getSize());
    }
}
