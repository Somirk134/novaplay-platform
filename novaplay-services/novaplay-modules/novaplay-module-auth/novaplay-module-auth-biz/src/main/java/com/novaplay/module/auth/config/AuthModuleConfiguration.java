package com.novaplay.module.auth.config;

import com.novaplay.module.auth.domain.gateway.AuthorizationGateway;
import com.novaplay.module.auth.domain.gateway.PasswordHasher;
import com.novaplay.module.auth.domain.model.vo.MenuNode;
import com.novaplay.module.auth.domain.service.AccountLockPolicy;
import com.novaplay.module.auth.domain.service.AuthenticationDomainService;
import com.novaplay.module.auth.domain.service.PasswordPolicy;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.util.Collections;
import java.util.List;

/**
 * auth module Spring configuration: registers the framework-agnostic
 * domain services (plain classes, no Spring annotations) and shared
 * infrastructure defaults.
 */
@Configuration
public class AuthModuleConfiguration {

    /**
     * Injectable clock so every time-dependent use case is testable.
     */
    @Bean
    @ConditionalOnMissingBean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public PasswordPolicy passwordPolicy() {
        return new PasswordPolicy();
    }

    @Bean
    public AccountLockPolicy accountLockPolicy() {
        return new AccountLockPolicy();
    }

    @Bean
    public AuthenticationDomainService authenticationDomainService(PasswordHasher passwordHasher) {
        return new AuthenticationDomainService(passwordHasher);
    }

    /**
     * Empty RBAC fallback: role/permission/menu data lives in the system
     * domain; until that domain publishes its adapter, accounts carry no
     * roles or permissions.
     */
    @Bean
    @ConditionalOnMissingBean
    public AuthorizationGateway authorizationGateway() {
        return new AuthorizationGateway() {
            @Override
            public List<String> findRoles(Long accountId) {
                return Collections.emptyList();
            }

            @Override
            public List<String> findPermissions(Long accountId) {
                return Collections.emptyList();
            }

            @Override
            public List<MenuNode> findMenus(Long accountId) {
                return Collections.emptyList();
            }
        };
    }
}
