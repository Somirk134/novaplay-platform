package com.novaplay.common.constant;

/**
 * Global application constants.
 */
public final class CommonConstants {

    private CommonConstants() {
    }

    public static final String APPLICATION_NAME = "novaplay-server";
    public static final String TRACE_ID_HEADER = "X-Trace-Id";
    public static final String TRACE_ID_MDC_KEY = "traceId";
    public static final String DEFAULT_CHARSET = "UTF-8";
    public static final String DATE_PATTERN = "yyyy-MM-dd";
    public static final String TIME_PATTERN = "HH:mm:ss";
    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    public static final String DEFAULT_TIME_ZONE = "GMT+8";
    public static final int DEFAULT_PAGE_NUM = 1;
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 200;
    public static final int DELETED_NO = 0;
    public static final int DELETED_YES = 1;
    public static final long INITIAL_VERSION = 0L;
}
