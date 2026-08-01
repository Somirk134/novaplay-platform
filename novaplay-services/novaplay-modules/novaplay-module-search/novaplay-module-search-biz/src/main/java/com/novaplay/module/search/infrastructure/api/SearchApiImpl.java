package com.novaplay.module.search.infrastructure.api;

import com.novaplay.module.search.api.SearchApi;
import com.novaplay.module.search.api.dto.*;
import com.novaplay.module.search.application.assembler.SearchCommandAssembler;
import com.novaplay.module.search.application.service.SearchApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class SearchApiImpl implements SearchApi {
    private final SearchApplicationService applicationService;

    @Override
    public void recordSearchHistory(RecordSearchHistoryCommand command) {
        applicationService.recordSearchHistory(SearchCommandAssembler.toRecordHistory(command));
    }

    @Override
    public void clearSearchHistory(ClearSearchHistoryCommand command) {
        applicationService.clearSearchHistory(SearchCommandAssembler.toClearHistory(command));
    }

    @Override
    public void deleteSearchHistory(DeleteSearchHistoryCommand command) {
        applicationService.deleteSearchHistory(SearchCommandAssembler.toDeleteHistory(command));
    }

    @Override
    public void incrementHotKeyword(IncrementHotKeywordCommand command) {
        applicationService.incrementHotKeyword(SearchCommandAssembler.toIncrementHot(command));
    }

    @Override
    public Long upsertSearchTag(UpsertSearchTagCommand command) {
        return applicationService.upsertSearchTag(SearchCommandAssembler.toUpsertTag(command));
    }

    @Override
    public void bindSearchTag(BindSearchTagCommand command) {
        applicationService.bindSearchTag(SearchCommandAssembler.toBindTag(command));
    }
}
