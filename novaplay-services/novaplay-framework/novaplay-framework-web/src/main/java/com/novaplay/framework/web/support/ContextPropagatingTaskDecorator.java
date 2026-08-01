package com.novaplay.framework.web.support;

import com.novaplay.common.context.UserContext;
import com.novaplay.common.context.UserContextHolder;
import org.slf4j.MDC;
import org.springframework.core.task.TaskDecorator;
import org.springframework.lang.NonNull;

import java.util.Map;

/**
 * Propagates MDC (traceId) and user context from the submitting thread to
 * async worker threads, and cleans them up afterwards.
 */
public class ContextPropagatingTaskDecorator implements TaskDecorator {

    @Override
    @NonNull
    public Runnable decorate(@NonNull Runnable runnable) {
        Map<String, String> mdcContext = MDC.getCopyOfContextMap();
        UserContext userContext = UserContextHolder.get();
        return () -> {
            if (mdcContext != null) {
                MDC.setContextMap(mdcContext);
            }
            if (userContext != null) {
                UserContextHolder.set(userContext);
            }
            try {
                runnable.run();
            } finally {
                UserContextHolder.clear();
                MDC.clear();
            }
        };
    }
}
