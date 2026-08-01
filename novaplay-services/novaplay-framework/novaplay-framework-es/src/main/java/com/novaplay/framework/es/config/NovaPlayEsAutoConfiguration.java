package com.novaplay.framework.es.config;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import com.novaplay.framework.es.core.BulkProcessor;
import com.novaplay.framework.es.core.EsClientFactory;
import com.novaplay.framework.es.core.IndexManager;
import com.novaplay.framework.es.properties.EsProperties;
import com.novaplay.framework.es.provider.ElasticSearchProvider;
import com.novaplay.framework.es.provider.NoOpSearchProvider;
import com.novaplay.framework.es.spi.SearchProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Elasticsearch auto configuration.
 */
@AutoConfiguration
@EnableConfigurationProperties(EsProperties.class)
public class NovaPlayEsAutoConfiguration {

    @Configuration
    @ConditionalOnProperty(prefix = "novaplay.es", name = "enabled", havingValue = "false")
    @ConditionalOnMissingBean(SearchProvider.class)
    static class DisabledEsConfiguration {

        @Bean
        public SearchProvider searchProvider() {
            return new NoOpSearchProvider();
        }
    }

    @Configuration
    @Profile("standalone")
    @ConditionalOnMissingBean(SearchProvider.class)
    static class StandaloneEsConfiguration {

        @Bean
        public SearchProvider searchProvider() {
            return new NoOpSearchProvider();
        }
    }

    @Configuration
    @ConditionalOnProperty(prefix = "novaplay.es", name = "enabled", havingValue = "true", matchIfMissing = true)
    @Profile("!standalone")
    static class EnabledEsConfiguration {

        @Bean(destroyMethod = "close")
        @ConditionalOnMissingBean
        public EsClientFactory esClientFactory(EsProperties properties) {
            return new EsClientFactory(properties);
        }

        @Bean
        @ConditionalOnMissingBean
        public ElasticsearchClient elasticsearchClient(EsClientFactory esClientFactory) {
            return esClientFactory.getElasticsearchClient();
        }

        @Bean
        @ConditionalOnMissingBean
        public IndexManager indexManager(ElasticsearchClient elasticsearchClient) {
            return new IndexManager(elasticsearchClient);
        }

        @Bean(destroyMethod = "close")
        @ConditionalOnMissingBean
        public BulkProcessor bulkProcessor(ElasticsearchClient elasticsearchClient, EsProperties properties) {
            return new BulkProcessor(elasticsearchClient, properties);
        }

        @Bean
        @ConditionalOnMissingBean
        public SearchProvider searchProvider(ElasticsearchClient elasticsearchClient,
                                             IndexManager indexManager,
                                             BulkProcessor bulkProcessor) {
            return new ElasticSearchProvider(elasticsearchClient, indexManager, bulkProcessor);
        }
    }
}
