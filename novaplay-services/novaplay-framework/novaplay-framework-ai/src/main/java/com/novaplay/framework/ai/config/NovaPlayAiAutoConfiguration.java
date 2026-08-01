package com.novaplay.framework.ai.config;

import com.novaplay.common.ai.AiGatewayService;
import com.novaplay.framework.ai.service.StubAiGatewayService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * AI gateway auto configuration.
 */
@AutoConfiguration
public class NovaPlayAiAutoConfiguration {

    @Bean
    public AiGatewayService aiGatewayService() {
        return new StubAiGatewayService();
    }
}
