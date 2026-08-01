package com.novaplay.framework.web.config;

import com.novaplay.framework.web.feign.FeignTraceIdInterceptor;
import com.novaplay.framework.web.feign.NovaPlayFeignErrorDecoder;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * OpenFeign auto configuration: traceId header propagation and unified
 * error decoding. Active only when Feign is on the classpath.
 */
@AutoConfiguration
@ConditionalOnClass(RequestInterceptor.class)
public class NovaPlayFeignAutoConfiguration {

    @Bean
    public RequestInterceptor feignTraceIdInterceptor() {
        return new FeignTraceIdInterceptor();
    }

    @Bean
    @ConditionalOnMissingBean
    public ErrorDecoder novaPlayFeignErrorDecoder() {
        return new NovaPlayFeignErrorDecoder();
    }
}
