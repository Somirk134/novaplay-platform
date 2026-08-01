package com.novaplay.common.util;

import com.novaplay.common.constant.CommonConstants;
import org.slf4j.MDC;

import java.util.UUID;

/**
 * Trace ID utilities for distributed tracing.
 */
public final class TraceUtils {

    private TraceUtils() {
    }

    public static String generateTraceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    public static void setTraceId(String traceId) {
        MDC.put(CommonConstants.TRACE_ID_MDC_KEY, traceId);
    }

    public static String getTraceId() {
        return MDC.get(CommonConstants.TRACE_ID_MDC_KEY);
    }

    public static void clear() {
        MDC.remove(CommonConstants.TRACE_ID_MDC_KEY);
    }
}
