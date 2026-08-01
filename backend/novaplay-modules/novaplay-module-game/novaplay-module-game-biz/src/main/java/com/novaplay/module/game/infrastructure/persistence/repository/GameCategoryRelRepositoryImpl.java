package com.novaplay.module.game.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.game.domain.model.GameCategoryRel;
import com.novaplay.module.game.domain.repository.GameCategoryRelRepository;
import com.novaplay.module.game.infrastructure.converter.GamePersistenceConverter;
import com.novaplay.module.game.infrastructure.persistence.dataobject.GameCategoryRelDO;
import com.novaplay.module.game.infrastructure.persistence.mapper.GameCategoryRelMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class GameCategoryRelRepositoryImpl implements GameCategoryRelRepository {

    private final GameCategoryRelMapper relMapper;

    @Override
    public List<GameCategoryRel> findByGameId(Long gameId) {
        return relMapper.selectList(Wrappers.lambdaQuery(GameCategoryRelDO.class)
                        .eq(GameCategoryRelDO::getGameId, gameId))
                .stream()
                .map(GamePersistenceConverter::toCategoryRelDomain)
                .toList();
    }

    @Override
    public List<GameCategoryRel> findByCategoryId(Long categoryId) {
        return relMapper.selectList(Wrappers.lambdaQuery(GameCategoryRelDO.class)
                        .eq(GameCategoryRelDO::getCategoryId, categoryId))
                .stream()
                .map(GamePersistenceConverter::toCategoryRelDomain)
                .toList();
    }

    @Override
    public boolean exists(Long gameId, Long categoryId) {
        return relMapper.selectCount(Wrappers.lambdaQuery(GameCategoryRelDO.class)
                .eq(GameCategoryRelDO::getGameId, gameId)
                .eq(GameCategoryRelDO::getCategoryId, categoryId)) > 0;
    }

    @Override
    public GameCategoryRel save(GameCategoryRel rel) {
        GameCategoryRelDO d = GamePersistenceConverter.toCategoryRelDO(rel);
        relMapper.insert(d);
        return GamePersistenceConverter.toCategoryRelDomain(relMapper.selectById(d.getId()));
    }

    @Override
    public void deleteByGameIdAndCategoryId(Long gameId, Long categoryId) {
        relMapper.delete(Wrappers.lambdaQuery(GameCategoryRelDO.class)
                .eq(GameCategoryRelDO::getGameId, gameId)
                .eq(GameCategoryRelDO::getCategoryId, categoryId));
    }

    @Override
    public void deleteByGameId(Long gameId) {
        relMapper.delete(Wrappers.lambdaQuery(GameCategoryRelDO.class)
                .eq(GameCategoryRelDO::getGameId, gameId));
    }
}
