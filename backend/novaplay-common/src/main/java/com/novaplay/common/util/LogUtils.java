package com.novaplay.common.util;

import com.novaplay.common.constant.CommonConstants;
import org.slf4j.Logger;
import org.slf4j.MDC;

/**
 * Unified logging utilities with trace ID support.
 */
public final class LogUtils {

    private LogUtils() {
    }

    public static void bindTraceId(String traceId) {
        MDC.put(CommonConstants.TRACE_ID_MDC_KEY, traceId);
    }

    public static void clearTraceId() {
        MDC.remove(CommonConstants.TRACE_ID_MDC_KEY);
    }

    public static void info(Logger logger, String message, Object... args) {
        logger.info("[traceId={}] " + message, prependTraceId(args));
    }

    public static void warn(Logger logger, String message, Object... args) {
        logger.warn("[traceId={}] " + message, prependTraceId(args));
    }

    public static void error(Logger logger, String message, Throwable throwable) {
        logger.error("[traceId={}] {}", TraceUtils.getTraceId(), message, throwable);
    }

    private static Object[] prependTraceId(Object... args) {
        Object[] result = new Object[args.length + 1];
        result[0] = TraceUtils.getTraceId();
        System.arraycopy(args, 0, result, 1, args.length);
        return result;
    }
}
