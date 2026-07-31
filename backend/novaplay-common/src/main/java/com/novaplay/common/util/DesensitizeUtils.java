package com.novaplay.common.util;

import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.StrUtil;

/**
 * Data masking utilities for logs and API responses.
 */
public final class DesensitizeUtils {

    private DesensitizeUtils() {
    }

    public static String mobile(String mobile) {
        return DesensitizedUtil.mobilePhone(mobile);
    }

    public static String idCard(String idCard) {
        return DesensitizedUtil.idCardNum(idCard, 6, 4);
    }

    public static String email(String email) {
        return DesensitizedUtil.email(email);
    }

    public static String bankCard(String bankCard) {
        return DesensitizedUtil.bankCard(bankCard);
    }

    public static String chineseName(String name) {
        return DesensitizedUtil.chineseName(name);
    }

    /**
     * Generic masking: keep {@code head} and {@code tail} characters visible.
     */
    public static String mask(String value, int head, int tail) {
        if (StrUtil.isBlank(value) || value.length() <= head + tail) {
            return value;
        }
        return StrUtil.hide(value, head, value.length() - tail);
    }
}
