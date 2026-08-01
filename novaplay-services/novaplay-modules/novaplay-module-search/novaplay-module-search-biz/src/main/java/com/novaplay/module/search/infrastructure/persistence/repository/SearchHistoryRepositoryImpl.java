package com.novaplay.module.search.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.model.SearchHistory;
import com.novaplay.module.search.domain.repository.SearchHistoryRepository;
import com.novaplay.module.search.infrastructure.converter.SearchPersistenceConverter;
import com.novaplay.module.search.infrastructure.persistence.dataobject.SearchHistoryDO;
import com.novaplay.module.search.infrastructure.persistence.mapper.SearchHistoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class SearchHistoryRepositoryImpl implements SearchHistoryRepository {
    private final SearchHistoryMapper mapper;

    @Override
    public Optional<SearchHistory> findById(Long id) {
        SearchHistoryDO row = mapper.selectById(id);
        return row == null ? Optional.empty() : Optional.of(SearchPersistenceConverter.toHistoryDomain(row));
    }

    @Override
    public Optional<SearchHistory> findByUserKeywordType(Long userId, String keywordNormalized, SearchType searchType) {
        SearchHistoryDO row = mapper.selectOne(Wrappers.lambdaQuery(SearchHistoryDO.class)
                .eq(SearchHistoryDO::getUserId, userId)
                .eq(SearchHistoryDO::getKeywordNormalized, keywordNormalized)
                .eq(SearchHistoryDO::getSearchType, searchType.name())
                .last("LIMIT 1"));
        return row == null ? Optional.empty() : Optional.of(SearchPersistenceConverter.toHistoryDomain(row));
    }

    @Override
    public List<SearchHistory> findByUserId(Long userId, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(SearchHistoryDO.class)
                .eq(SearchHistoryDO::getUserId, userId)
                .orderByDesc(SearchHistoryDO::getLastSearchedAt)
                .last("LIMIT " + limit))
                .stream().map(SearchPersistenceConverter::toHistoryDomain).toList();
    }

    @Override
    public SearchHistory save(SearchHistory history) {
        SearchHistoryDO d = SearchPersistenceConverter.toHistoryDO(history);
        mapper.insert(d);
        return findById(d.getId()).orElseThrow();
    }

    @Override
    public void update(SearchHistory history) {
        SearchHistoryDO d = SearchPersistenceConverter.toHistoryDO(history);
        d.setId(history.getId());
        mapper.updateById(d);
    }

    @Override
    public void deleteById(Long id) {
        mapper.deleteById(id);
    }

    @Override
    public void deleteAllByUserId(Long userId) {
        mapper.delete(Wrappers.lambdaQuery(SearchHistoryDO.class).eq(SearchHistoryDO::getUserId, userId));
    }

    @Override
    public long countByUserId(Long userId) {
        return mapper.selectCount(Wrappers.lambdaQuery(SearchHistoryDO.class).eq(SearchHistoryDO::getUserId, userId));
    }
}
