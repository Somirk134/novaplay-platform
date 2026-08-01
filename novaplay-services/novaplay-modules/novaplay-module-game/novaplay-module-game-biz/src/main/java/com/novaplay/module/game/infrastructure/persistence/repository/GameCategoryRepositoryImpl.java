package com.novaplay.module.game.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.game.domain.model.GameCategory;
import com.novaplay.module.game.domain.repository.GameCategoryRepository;
import com.novaplay.module.game.infrastructure.converter.GamePersistenceConverter;
import com.novaplay.module.game.infrastructure.persistence.dataobject.GameCategoryDO;
import com.novaplay.module.game.infrastructure.persistence.mapper.GameCategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class GameCategoryRepositoryImpl implements GameCategoryRepository {

    private final GameCategoryMapper categoryMapper;

    @Override
    public Optional<GameCategory> findById(Long id) {
        return Optional.ofNullable(categoryMapper.selectById(id))
                .map(GamePersistenceConverter::toCategoryDomain);
    }

    @Override
    public Optional<GameCategory> findByCode(String categoryCode) {
        GameCategoryDO found = categoryMapper.selectOne(Wrappers.lambdaQuery(GameCategoryDO.class)
                .eq(GameCategoryDO::getCategoryCode, categoryCode)
                .last("LIMIT 1"));
        return Optional.ofNullable(found).map(GamePersistenceConverter::toCategoryDomain);
    }

    @Override
    public boolean existsByCode(String categoryCode) {
        return categoryMapper.selectCount(Wrappers.lambdaQuery(GameCategoryDO.class)
                .eq(GameCategoryDO::getCategoryCode, categoryCode)) > 0;
    }

    @Override
    public List<GameCategory> findAll() {
        return categoryMapper.selectList(Wrappers.lambdaQuery(GameCategoryDO.class)
                        .orderByAsc(GameCategoryDO::getSortOrder))
                .stream()
                .map(GamePersistenceConverter::toCategoryDomain)
                .toList();
    }

    @Override
    public GameCategory save(GameCategory category) {
        GameCategoryDO d = GamePersistenceConverter.toCategoryDO(category);
        categoryMapper.insert(d);
        return GamePersistenceConverter.toCategoryDomain(categoryMapper.selectById(d.getId()));
    }

    @Override
    public void update(GameCategory category) {
        GameCategoryDO d = GamePersistenceConverter.toCategoryDO(category);
        d.setId(category.getId());
        categoryMapper.updateById(d);
    }
}
