package com.novaplay.module.search.domain.repository;

import com.novaplay.module.search.domain.model.SearchTag;
import java.util.List;
import java.util.Optional;

public interface SearchTagRepository {
    Optional<SearchTag> findById(Long id);
    Optional<SearchTag> findByCode(String tagCode);
    List<SearchTag> findEnabled();
    SearchTag save(SearchTag tag);
    void update(SearchTag tag);
}
