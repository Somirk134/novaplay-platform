package com.novaplay.common.util;

import cn.hutool.core.util.StrUtil;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * File name and object key utilities for unified storage layout.
 */
public final class FileUtils {

    private static final DateTimeFormatter PATH_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    private FileUtils() {
    }

    /**
     * Extract the lowercase file extension without dot; empty if absent.
     */
    public static String getExtension(String fileName) {
        if (StrUtil.isBlank(fileName)) {
            return "";
        }
        int index = fileName.lastIndexOf('.');
        return index < 0 ? "" : fileName.substring(index + 1).toLowerCase();
    }

    /**
     * Build a collision-free, date-partitioned object key:
     * {@code {prefix}/yyyy/MM/dd/{uuid}.{ext}}.
     */
    public static String buildObjectKey(String prefix, String originalFileName) {
        String datePath = PATH_FORMATTER.format(LocalDate.now());
        String uuid = UUID.randomUUID().toString().replace("-", "");
        String extension = getExtension(originalFileName);
        String suffix = extension.isEmpty() ? "" : "." + extension;
        return StrUtil.isBlank(prefix)
                ? datePath + "/" + uuid + suffix
                : StrUtil.removeSuffix(prefix, "/") + "/" + datePath + "/" + uuid + suffix;
    }

    /**
     * Human readable size, e.g. "1.5 MB".
     */
    public static String readableSize(long bytes) {
        return cn.hutool.core.io.unit.DataSizeUtil.format(bytes);
    }
}
