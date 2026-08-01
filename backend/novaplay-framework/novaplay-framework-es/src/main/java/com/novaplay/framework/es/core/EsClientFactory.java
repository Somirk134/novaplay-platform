package com.novaplay.framework.es.core;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import com.novaplay.framework.es.properties.EsProperties;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.List;

/**
 * Creates and manages the Elasticsearch REST client connection pool.
 */
@Slf4j
public class EsClientFactory implements AutoCloseable {

    @Getter
    private final RestClient restClient;

    @Getter
    private final ElasticsearchClient elasticsearchClient;

    public EsClientFactory(EsProperties properties) {
        HttpHost[] hosts = properties.getHosts().stream()
                .map(this::parseHost)
                .toArray(HttpHost[]::new);

        RestClientBuilder builder = RestClient.builder(hosts);
        int timeoutMillis = (int) properties.getConnectTimeout().toMillis();
        builder.setRequestConfigCallback(requestConfigBuilder -> requestConfigBuilder
                .setConnectTimeout(timeoutMillis)
                .setSocketTimeout(timeoutMillis));

        if (StringUtils.hasText(properties.getUsername())) {
            BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
            credentialsProvider.setCredentials(AuthScope.ANY,
                    new UsernamePasswordCredentials(properties.getUsername(), properties.getPassword()));
            builder.setHttpClientConfigCallback(httpClientBuilder ->
                    httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider));
        }

        this.restClient = builder.build();
        RestClientTransport transport = new RestClientTransport(restClient, new JacksonJsonpMapper());
        this.elasticsearchClient = new ElasticsearchClient(transport);
        log.info("Elasticsearch client initialized for hosts: {}", properties.getHosts());
    }

    private HttpHost parseHost(String host) {
        String normalized = host.trim();
        if (normalized.startsWith("http://")) {
            normalized = normalized.substring("http://".length());
            return HttpHost.create("http://" + normalized);
        }
        if (normalized.startsWith("https://")) {
            return HttpHost.create(normalized);
        }
        return HttpHost.create("http://" + normalized);
    }

    @Override
    public void close() {
        try {
            restClient.close();
        } catch (IOException exception) {
            log.warn("Failed to close Elasticsearch REST client", exception);
        }
    }
}
