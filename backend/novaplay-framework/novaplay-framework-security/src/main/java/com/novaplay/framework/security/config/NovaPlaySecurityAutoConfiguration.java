package com.novaplay.framework.security.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpInterface;
import com.novaplay.common.security.PermissionService;
import com.novaplay.framework.security.core.DelegatingStpInterface;
import com.novaplay.framework.security.filter.LoginContextFilter;
import com.novaplay.framework.security.handler.SaTokenExceptionHandler;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token security auto configuration: permission model, annotation
 * interceptor, login context propagation and unified auth exception
 * responses. Token behavior itself is configured via {@code sa-token.*}
 * properties in application.yml.
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class NovaPlaySecurityAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public StpInterface stpInterface(ObjectProvider<PermissionService> permissionServiceProvider) {
        return new DelegatingStpInterface(permissionServiceProvider);
    }

    /**
     * Enables Sa-Token annotations ({@code @SaCheckLogin},
     * {@code @SaCheckPermission}, {@code @SaCheckRole}) on controllers.
     */
    @Bean
    public WebMvcConfigurer saTokenAnnotationConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(new SaInterceptor()).addPathPatterns("/**");
            }
        };
    }

    @Bean
    public FilterRegistrationBean<LoginContextFilter> loginContextFilter() {
        FilterRegistrationBean<LoginContextFilter> bean = new FilterRegistrationBean<>();
        bean.setFilter(new LoginContextFilter());
        bean.addUrlPatterns("/*");
        bean.setOrder(Ordered.HIGHEST_PRECEDENCE + 2);
        return bean;
    }

    @Bean
    @ConditionalOnMissingBean
    public SaTokenExceptionHandler saTokenExceptionHandler() {
        return new SaTokenExceptionHandler();
    }
}
