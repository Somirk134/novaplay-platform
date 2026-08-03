package com.novaplay.module.game.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.game.domain.enums.GameStatus;
import com.novaplay.module.game.domain.model.Game;
import com.novaplay.module.game.domain.repository.GameRepository;
import com.novaplay.module.game.domain.repository.GameSearchCriteria;
import com.novaplay.module.game.infrastructure.converter.GamePersistenceConverter;
import com.novaplay.module.game.infrastructure.persistence.dataobject.GameGameDO;
import com.novaplay.module.game.infrastructure.persistence.mapper.GameGameMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class GameRepositoryImpl implements GameRepository {

    private final GameGameMapper gameMapper;

    @Override
    public Optional<Game> findById(Long id) {
        return Optional.ofNullable(gameMapper.selectById(id))
                .map(GamePersistenceConverter::toGameDomain);
    }

    @Override
    public Optional<Game> findByCode(String gameCode) {
        GameGameDO found = gameMapper.selectOne(Wrappers.lambdaQuery(GameGameDO.class)
                .eq(GameGameDO::getGameCode, gameCode)
                .last("LIMIT 1"));
        return Optional.ofNullable(found).map(GamePersistenceConverter::toGameDomain);
    }

    @Override
    public boolean existsByCode(String gameCode) {
        return gameMapper.selectCount(Wrappers.lambdaQuery(GameGameDO.class)
                .eq(GameGameDO::getGameCode, gameCode)) > 0;
    }

    @Override
    public List<Game> findByStatus(GameStatus status) {
        return gameMapper.selectList(Wrappers.lambdaQuery(GameGameDO.class)
                        .eq(GameGameDO::getStatus, status.name())
                        .orderByAsc(GameGameDO::getSortOrder))
                .stream()
                .map(GamePersistenceConverter::toGameDomain)
                .toList();
    }

    @Override
    public List<Game> search(GameSearchCriteria criteria, int offset, int limit) {
        var query = Wrappers.lambdaQuery(GameGameDO.class);
        query.eq(criteria.gameId() != null, GameGameDO::getId, criteria.gameId())
                .like(criteria.gameCode() != null, GameGameDO::getGameCode, criteria.gameCode())
                .like(criteria.gameName() != null, GameGameDO::getGameName, criteria.gameName())
                .eq(criteria.status() != null, GameGameDO::getStatus,
                        criteria.status() == null ? null : criteria.status().name())
                .eq(criteria.hot() != null, GameGameDO::getIsHot, criteria.hot())
                .eq(criteria.newGame() != null, GameGameDO::getIsNew, criteria.newGame())
                .orderByAsc(GameGameDO::getSortOrder)
                .orderByAsc(GameGameDO::getId)
                .last("LIMIT " + Math.max(offset, 0) + "," + Math.max(limit, 1));
        return gameMapper.selectList(query).stream()
                .map(GamePersistenceConverter::toGameDomain)
                .toList();
    }

    @Override
    public long count(GameSearchCriteria criteria) {
        var query = Wrappers.lambdaQuery(GameGameDO.class);
        query.eq(criteria.gameId() != null, GameGameDO::getId, criteria.gameId())
                .like(criteria.gameCode() != null, GameGameDO::getGameCode, criteria.gameCode())
                .like(criteria.gameName() != null, GameGameDO::getGameName, criteria.gameName())
                .eq(criteria.status() != null, GameGameDO::getStatus,
                        criteria.status() == null ? null : criteria.status().name())
                .eq(criteria.hot() != null, GameGameDO::getIsHot, criteria.hot())
                .eq(criteria.newGame() != null, GameGameDO::getIsNew, criteria.newGame());
        return gameMapper.selectCount(query);
    }

    @Override
    public Game save(Game game) {
        GameGameDO d = GamePersistenceConverter.toGameDO(game);
        gameMapper.insert(d);
        return GamePersistenceConverter.toGameDomain(gameMapper.selectById(d.getId()));
    }

    @Override
    public void update(Game game) {
        GameGameDO d = GamePersistenceConverter.toGameDO(game);
        d.setId(game.getId());
        gameMapper.updateById(d);
    }
}
