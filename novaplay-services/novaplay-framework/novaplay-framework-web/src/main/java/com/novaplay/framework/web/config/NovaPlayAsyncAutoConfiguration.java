package com.novaplay.framework.web.config;

import com.novaplay.framework.web.support.ContextPropagatingTaskDecorator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * Unified async execution setup.
 *
 * <p>Provides the shared executor used by {@code @Async} listeners; MDC
 * traceId and user context are propagated automatically.
 */
@Slf4j
@AutoConfiguration
@EnableAsync
public class NovaPlayAsyncAutoConfiguration implements AsyncConfigurer {

    public static final String EVENT_EXECUTOR = "novaplayEventExecutor";

    @Bean(name = EVENT_EXECUTOR)
    public ThreadPoolTaskExecutor novaplayEventExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setThreadNamePrefix("novaplay-event-");
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(16);
        executor.setQueueCapacity(1000);
        executor.setKeepAliveSeconds(60);
        executor.setTaskDecorator(new ContextPropagatingTaskDecorator());
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        return executor;
    }

    @Override
    public Executor getAsyncExecutor() {
        return novaplayEventExecutor();
    }

    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (ex, method, params) ->
                log.error("Async task failed: method={}", method.toGenericString(), ex);
    }
}
