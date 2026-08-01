package com.novaplay.module.search.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.model.HotKeyword;
import com.novaplay.module.search.domain.repository.HotKeywordRepository;
import com.novaplay.module.search.infrastructure.converter.SearchPersistenceConverter;
import com.novaplay.module.search.infrastructure.persistence.dataobject.SearchHotWordDO;
import com.novaplay.module.search.infrastructure.persistence.mapper.SearchHotWordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class HotKeywordRepositoryImpl implements HotKeywordRepository {
    private final SearchHotWordMapper mapper;

    @Override
    public Optional<HotKeyword> findById(Long id) {
        SearchHotWordDO row = mapper.selectById(id);
        return row == null ? Optional.empty() : Optional.of(SearchPersistenceConverter.toHotKeywordDomain(row));
    }

    @Override
    public Optional<HotKeyword> findByNormalizedKeyword(String keywordNormalized, SearchType searchType) {
        SearchHotWordDO row = mapper.selectOne(Wrappers.lambdaQuery(SearchHotWordDO.class)
                .eq(SearchHotWordDO::getKeywordNormalized, keywordNormalized)
                .eq(SearchHotWordDO::getSearchType, searchType.name())
                .last("LIMIT 1"));
        return row == null ? Optional.empty() : Optional.of(SearchPersistenceConverter.toHotKeywordDomain(row));
    }

    @Override
    public List<HotKeyword> findTopByType(SearchType searchType, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(SearchHotWordDO.class)
                .eq(SearchHotWordDO::getSearchType, searchType.name())
                .eq(SearchHotWordDO::getStatus, "ENABLED")
                .orderByDesc(SearchHotWordDO::getHotScore)
                .last("LIMIT " + limit))
                .stream().map(SearchPersistenceConverter::toHotKeywordDomain).toList();
    }

    @Override
    public HotKeyword save(HotKeyword keyword) {
        SearchHotWordDO d = SearchPersistenceConverter.toHotWordDO(keyword);
        mapper.insert(d);
        return findById(d.getId()).orElseThrow();
    }

    @Override
    public void update(HotKeyword keyword) {
        SearchHotWordDO d = SearchPersistenceConverter.toHotWordDO(keyword);
        d.setId(keyword.getId());
        mapper.updateById(d);
    }
}
