package com.novaplay.framework.es.spi;

import com.novaplay.framework.es.dto.BulkIndexRequest;
import com.novaplay.framework.es.dto.DeleteRequest;
import com.novaplay.framework.es.dto.SearchRequest;
import com.novaplay.framework.es.dto.SearchResponse;
import com.novaplay.framework.es.dto.SuggestRequest;
import com.novaplay.framework.es.dto.SuggestResponse;
import com.novaplay.framework.es.dto.UpdateRequest;

/**
 * Search capability SPI. Business modules depend on this abstraction only.
 */
public interface SearchProvider {

    SearchResponse search(SearchRequest request);

    SuggestResponse suggest(SuggestRequest request);

    void bulkIndex(BulkIndexRequest request);

    void delete(DeleteRequest request);

    void update(UpdateRequest request);

    boolean indexExists(String indexName);
}
