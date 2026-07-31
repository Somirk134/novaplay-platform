package com.novaplay.framework.web.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * OpenAPI documentation auto configuration (springdoc).
 *
 * <p>Knife4j can be layered on top later by adding its starter; the
 * springdoc {@link OpenAPI} bean below stays the single source of truth.
 */
@AutoConfiguration
@ConditionalOnClass(OpenAPI.class)
public class NovaPlayOpenApiAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public OpenAPI novaPlayOpenApi() {
        return new OpenAPI().info(new Info()
                .title("NovaPlay API")
                .description("NovaPlay platform unified API documentation")
                .version("v1")
                .contact(new Contact().name("NovaPlay Team"))
                .license(new License().name("Proprietary")));
    }
}
