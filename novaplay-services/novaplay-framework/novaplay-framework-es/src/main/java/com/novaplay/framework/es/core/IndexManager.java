package com.novaplay.framework.es.core;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.indices.ExistsRequest;
import co.elastic.clients.elasticsearch.indices.UpdateAliasesRequest;
import com.novaplay.framework.es.exception.SearchException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Map;

/**
 * Index lifecycle helper: create, mapping update, alias switch.
 */
@Slf4j
@RequiredArgsConstructor
public class IndexManager {

    private final ElasticsearchClient client;

    public boolean indexExists(String indexName) {
        try {
            return client.indices().exists(ExistsRequest.of(builder -> builder.index(indexName))).value();
        } catch (IOException exception) {
            throw new SearchException("Failed to check index existence: " + indexName, exception);
        }
    }

    public void createIndex(String indexName, Map<String, Object> mapping) {
        try {
            if (indexExists(indexName)) {
                log.debug("Index already exists, skip create: {}", indexName);
                return;
            }
            client.indices().create(CreateIndexRequest.of(builder -> builder.index(indexName)));
            log.info("Created Elasticsearch index: {}", indexName);
        } catch (IOException exception) {
            throw new SearchException("Failed to create index: " + indexName, exception);
        }
    }

    public void updateMapping(String indexName, Map<String, Object> mapping) {
        if (mapping == null || mapping.isEmpty()) {
            return;
        }
        log.info("Mapping update requested for index {} (stub - no-op for now)", indexName);
    }

    public void switchAlias(String alias, String newIndex) {
        try {
            client.indices().updateAliases(UpdateAliasesRequest.of(builder -> builder
                    .actions(action -> action
                            .add(add -> add.alias(alias).index(newIndex)))));
            log.info("Switched alias {} to index {}", alias, newIndex);
        } catch (IOException exception) {
            throw new SearchException("Failed to switch alias " + alias + " to " + newIndex, exception);
        }
    }
}
