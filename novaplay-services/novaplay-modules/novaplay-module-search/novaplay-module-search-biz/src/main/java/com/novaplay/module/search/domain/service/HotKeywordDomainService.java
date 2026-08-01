package com.novaplay.module.search.domain.service;

import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.model.HotKeyword;
import com.novaplay.module.search.domain.model.HotKeywordFactory;
import com.novaplay.module.search.domain.model.Keyword;
import com.novaplay.module.search.domain.repository.HotKeywordRepository;
import java.time.LocalDateTime;

public class HotKeywordDomainService {
    private final HotKeywordRepository hotKeywordRepository;

    public HotKeywordDomainService(HotKeywordRepository hotKeywordRepository) {
        this.hotKeywordRepository = hotKeywordRepository;
    }

    public HotKeyword increment(String keyword, SearchType searchType, long delta, LocalDateTime now) {
        Keyword kw = Keyword.of(keyword);
        return hotKeywordRepository.findByNormalizedKeyword(kw.getNormalizedValue(), searchType)
                .map(existing -> {
                    existing.incrementSearch(delta, now);
                    hotKeywordRepository.update(existing);
                    return existing;
                })
                .orElseGet(() -> {
                    HotKeyword created = HotKeywordFactory.createAuto(keyword, searchType, now);
                    created.incrementSearch(delta, now);
                    return hotKeywordRepository.save(created);
                });
    }
}
