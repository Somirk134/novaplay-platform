package com.novaplay.framework.es.provider;

import com.novaplay.framework.es.dto.BulkIndexRequest;
import com.novaplay.framework.es.dto.DeleteRequest;
import com.novaplay.framework.es.dto.SearchRequest;
import com.novaplay.framework.es.dto.SearchResponse;
import com.novaplay.framework.es.dto.SuggestRequest;
import com.novaplay.framework.es.dto.SuggestResponse;
import com.novaplay.framework.es.dto.UpdateRequest;
import com.novaplay.framework.es.spi.SearchProvider;

/**
 * No-op search provider for standalone mode or when ES is disabled.
 */
public class NoOpSearchProvider implements SearchProvider {

    @Override
    public SearchResponse search(SearchRequest request) {
        return SearchResponse.empty();
    }

    @Override
    public SuggestResponse suggest(SuggestRequest request) {
        return SuggestResponse.empty();
    }

    @Override
    public void bulkIndex(BulkIndexRequest request) {
        // no-op
    }

    @Override
    public void delete(DeleteRequest request) {
        // no-op
    }

    @Override
    public void update(UpdateRequest request) {
        // no-op
    }

    @Override
    public boolean indexExists(String indexName) {
        return false;
    }
}
