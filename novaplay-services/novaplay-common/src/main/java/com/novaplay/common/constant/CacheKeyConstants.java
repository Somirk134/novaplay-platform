package com.novaplay.common.constant;

/**
 * Cache key prefix constants.
 */
public final class CacheKeyConstants {

    private CacheKeyConstants() {
    }

    public static final String GLOBAL_PREFIX = "novaplay:";
    public static final String AUTH_TOKEN = GLOBAL_PREFIX + "auth:token:";
    public static final String SYS_CONFIG = GLOBAL_PREFIX + "sys:config:";
    public static final String SYS_DICT = GLOBAL_PREFIX + "sys:dict:";
}
