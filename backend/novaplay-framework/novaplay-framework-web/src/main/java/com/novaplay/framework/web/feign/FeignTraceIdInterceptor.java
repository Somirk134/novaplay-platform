package com.novaplay.framework.web.feign;

import com.novaplay.common.constant.CommonConstants;
import com.novaplay.common.util.TraceUtils;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.util.StringUtils;

/**
 * Propagates the current traceId to downstream services on every
 * Feign call so cross-service logs stay correlated.
 */
public class FeignTraceIdInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        String traceId = TraceUtils.getTraceId();
        if (StringUtils.hasText(traceId)) {
            template.header(CommonConstants.TRACE_ID_HEADER, traceId);
        }
    }
}
