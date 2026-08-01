package com.novaplay.module.search.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.search.domain.model.SearchTag;
import com.novaplay.module.search.domain.model.TagRelation;
import com.novaplay.module.search.domain.repository.SearchTagRepository;
import com.novaplay.module.search.infrastructure.converter.SearchPersistenceConverter;
import com.novaplay.module.search.infrastructure.persistence.dataobject.SearchTagDO;
import com.novaplay.module.search.infrastructure.persistence.dataobject.SearchTagRelationDO;
import com.novaplay.module.search.infrastructure.persistence.mapper.SearchTagMapper;
import com.novaplay.module.search.infrastructure.persistence.mapper.SearchTagRelationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class SearchTagRepositoryImpl implements SearchTagRepository {
    private final SearchTagMapper tagMapper;
    private final SearchTagRelationMapper relationMapper;

    @Override
    public Optional<SearchTag> findById(Long id) {
        SearchTagDO row = tagMapper.selectById(id);
        if (row == null) return Optional.empty();
        return Optional.of(loadAggregate(row));
    }

    @Override
    public Optional<SearchTag> findByCode(String tagCode) {
        SearchTagDO row = tagMapper.selectOne(Wrappers.lambdaQuery(SearchTagDO.class)
                .eq(SearchTagDO::getTagCode, tagCode).last("LIMIT 1"));
        if (row == null) return Optional.empty();
        return Optional.of(loadAggregate(row));
    }

    @Override
    public List<SearchTag> findEnabled() {
        return tagMapper.selectList(Wrappers.lambdaQuery(SearchTagDO.class)
                .eq(SearchTagDO::getStatus, "ENABLED")
                .orderByAsc(SearchTagDO::getSortOrder))
                .stream().map(this::loadAggregate).toList();
    }

    @Override
    public SearchTag save(SearchTag tag) {
        SearchTagDO d = SearchPersistenceConverter.toTagDO(tag);
        tagMapper.insert(d);
        for (TagRelation rel : tag.getRelations()) {
            SearchTagRelationDO rd = SearchPersistenceConverter.toRelationDO(rel);
            rd.setTagId(d.getId());
            relationMapper.insert(rd);
        }
        return findById(d.getId()).orElseThrow();
    }

    @Override
    public void update(SearchTag tag) {
        SearchTagDO d = SearchPersistenceConverter.toTagDO(tag);
        d.setId(tag.getId());
        tagMapper.updateById(d);
        for (TagRelation rel : tag.getRelations()) {
            if (rel.getId() == null) {
                SearchTagRelationDO rd = SearchPersistenceConverter.toRelationDO(rel);
                rd.setTagId(tag.getId());
                relationMapper.insert(rd);
            }
        }
    }

    private SearchTag loadAggregate(SearchTagDO row) {
        List<SearchTagRelationDO> relations = relationMapper.selectList(
                Wrappers.lambdaQuery(SearchTagRelationDO.class).eq(SearchTagRelationDO::getTagId, row.getId()));
        return SearchPersistenceConverter.toTagDomain(row, relations);
    }
}
