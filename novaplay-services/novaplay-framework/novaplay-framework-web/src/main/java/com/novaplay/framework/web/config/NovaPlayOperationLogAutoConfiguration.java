package com.novaplay.framework.web.config;

import com.novaplay.common.log.OperationLogRecorder;
import com.novaplay.framework.web.log.OperationLogAspect;
import com.novaplay.framework.web.log.Slf4jOperationLogRecorder;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * Operation log auto configuration (aspect + default recorder).
 */
@AutoConfiguration
public class NovaPlayOperationLogAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public OperationLogRecorder operationLogRecorder() {
        return new Slf4jOperationLogRecorder();
    }

    @Bean
    @ConditionalOnMissingBean
    public OperationLogAspect operationLogAspect(OperationLogRecorder recorder) {
        return new OperationLogAspect(recorder);
    }
}
