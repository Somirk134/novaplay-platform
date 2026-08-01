package com.novaplay.module.search.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.search.domain.enums.SearchErrorCode;
import com.novaplay.module.search.domain.enums.SearchTagSource;
import com.novaplay.module.search.domain.enums.SearchTagStatus;
import com.novaplay.module.search.domain.enums.TargetType;
import com.novaplay.module.search.domain.model.SearchTag;
import com.novaplay.module.search.domain.model.SearchTagFactory;
import com.novaplay.module.search.domain.repository.SearchTagRepository;

public class SearchTagDomainService {
    private final SearchTagRepository searchTagRepository;

    public SearchTagDomainService(SearchTagRepository searchTagRepository) {
        this.searchTagRepository = searchTagRepository;
    }

    public SearchTag upsert(String tagCode, String tagName, SearchTagStatus status) {
        return searchTagRepository.findByCode(tagCode)
                .map(existing -> {
                    existing.update(tagName, status);
                    searchTagRepository.update(existing);
                    return existing;
                })
                .orElseGet(() -> searchTagRepository.save(SearchTagFactory.create(tagCode, tagName)));
    }

    public SearchTag bind(Long tagId, TargetType targetType, Long targetId, SearchTagSource source) {
        SearchTag tag = searchTagRepository.findById(tagId)
                .orElseThrow(() -> new BusinessException(SearchErrorCode.SEARCH_TAG_NOT_FOUND));
        tag.bind(targetType, targetId, source);
        searchTagRepository.update(tag);
        return tag;
    }
}
