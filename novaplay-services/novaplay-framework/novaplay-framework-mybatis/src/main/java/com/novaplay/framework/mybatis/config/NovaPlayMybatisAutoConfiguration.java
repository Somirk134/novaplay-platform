package com.novaplay.framework.mybatis.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.core.incrementer.DefaultIdentifierGenerator;
import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.novaplay.common.id.IdService;
import com.novaplay.framework.mybatis.handler.AuditMetaObjectHandler;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import javax.sql.DataSource;

/**
 * MyBatis Plus auto configuration: pagination, optimistic locking,
 * audit column auto-fill and Snowflake ID generation.
 */
@AutoConfiguration
@ConditionalOnBean(DataSource.class)
@MapperScan("com.novaplay.module.**.infrastructure.persistence.mapper")
public class NovaPlayMybatisAutoConfiguration {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
        return interceptor;
    }

    @Bean
    @ConditionalOnMissingBean
    public MetaObjectHandler auditMetaObjectHandler() {
        return new AuditMetaObjectHandler();
    }

    /**
     * Bridges the unified {@link IdService} to MyBatis Plus so entity IDs
     * (ASSIGN_ID) share the same Snowflake sequence as the rest of the
     * platform; falls back to the MP default when no IdService is present.
     */
    @Bean
    @ConditionalOnMissingBean
    public IdentifierGenerator identifierGenerator(ObjectProvider<IdService> idServiceProvider) {
        IdService idService = idServiceProvider.getIfAvailable();
        if (idService == null) {
            return DefaultIdentifierGenerator.getInstance();
        }
        return entity -> idService.nextId();
    }
}
