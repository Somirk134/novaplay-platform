package com.novaplay.module.search.api;

import com.novaplay.module.search.api.dto.BindSearchTagCommand;
import com.novaplay.module.search.api.dto.ClearSearchHistoryCommand;
import com.novaplay.module.search.api.dto.DeleteSearchHistoryCommand;
import com.novaplay.module.search.api.dto.IncrementHotKeywordCommand;
import com.novaplay.module.search.api.dto.RecordSearchHistoryCommand;
import com.novaplay.module.search.api.dto.UpsertSearchTagCommand;

public interface SearchApi {

    void recordSearchHistory(RecordSearchHistoryCommand command);

    void clearSearchHistory(ClearSearchHistoryCommand command);

    void deleteSearchHistory(DeleteSearchHistoryCommand command);

    void incrementHotKeyword(IncrementHotKeywordCommand command);

    Long upsertSearchTag(UpsertSearchTagCommand command);

    void bindSearchTag(BindSearchTagCommand command);
}
