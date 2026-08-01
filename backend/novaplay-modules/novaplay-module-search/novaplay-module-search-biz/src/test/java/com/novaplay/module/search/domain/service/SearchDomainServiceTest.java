package com.novaplay.module.search.domain.service;

import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.gateway.SearchGateway;
import com.novaplay.module.search.domain.model.SearchCondition;
import com.novaplay.module.search.domain.model.SearchResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SearchDomainServiceTest {
    @Mock private SearchGateway searchGateway;

    @Test
    @DisplayName("execute delegates to SearchGateway")
    void execute() {
        SearchDomainService service = new SearchDomainService(searchGateway);
        when(searchGateway.search(any())).thenReturn(SearchResult.builder().total(2).page(1).size(20).build());
        SearchResult result = service.execute(SearchCondition.builder()
                .keyword("lol").searchTypes(List.of(SearchType.GAME)).page(1).size(20).build());
        assertThat(result.getTotal()).isEqualTo(2);
    }
}
