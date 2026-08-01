package com.novaplay.module.companion.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.companion.domain.model.*;
import com.novaplay.module.companion.domain.repository.CompanionGameRepository;
import com.novaplay.module.companion.infrastructure.converter.CompanionPersistenceConverter;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.*;
import com.novaplay.module.companion.infrastructure.persistence.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class CompanionGameRepositoryImpl implements CompanionGameRepository {

    private final CompanionGameMapper gameMapper;
    private final CompanionGameAreaMapper areaMapper;
    private final CompanionRankMapper rankMapper;
    private final CompanionHeroMapper heroMapper;
    private final CompanionPositionMapper positionMapper;
    private final CompanionSkillMapper skillMapper;

    @Override
    public Optional<CompanionGame> findById(Long id) {
        CompanionGameDO d = gameMapper.selectById(id);
        return Optional.ofNullable(d).map(this::loadWithChildren);
    }

    @Override
    public List<CompanionGame> findByCompanionId(Long companionId) {
        return gameMapper.selectList(Wrappers.lambdaQuery(CompanionGameDO.class)
                        .eq(CompanionGameDO::getCompanionId, companionId))
                .stream().map(this::loadWithChildren).toList();
    }

    @Override
    public Optional<CompanionGame> findByCompanionIdAndGameId(Long companionId, Long gameId) {
        CompanionGameDO d = gameMapper.selectOne(Wrappers.lambdaQuery(CompanionGameDO.class)
                .eq(CompanionGameDO::getCompanionId, companionId)
                .eq(CompanionGameDO::getGameId, gameId)
                .last("LIMIT 1"));
        return Optional.ofNullable(d).map(this::loadWithChildren);
    }

    @Override
    public CompanionGame save(CompanionGame game) {
        CompanionGameDO d = CompanionPersistenceConverter.toGameDO(game);
        gameMapper.insert(d);
        saveChildren(d.getId(), game);
        return findById(d.getId()).orElseThrow();
    }

    @Override
    public void update(CompanionGame game) {
        CompanionGameDO d = CompanionPersistenceConverter.toGameDO(game);
        d.setId(game.getId());
        gameMapper.updateById(d);
        deleteChildren(game.getId());
        saveChildren(game.getId(), game);
    }

    private CompanionGame loadWithChildren(CompanionGameDO d) {
        Long companionGameId = d.getId();
        List<GameArea> areas = areaMapper.selectList(Wrappers.lambdaQuery(CompanionGameAreaDO.class)
                        .eq(CompanionGameAreaDO::getCompanionGameId, companionGameId))
                .stream().map(CompanionPersistenceConverter::toAreaDomain).toList();
        List<GameRank> ranks = rankMapper.selectList(Wrappers.lambdaQuery(CompanionRankDO.class)
                        .eq(CompanionRankDO::getCompanionGameId, companionGameId))
                .stream().map(CompanionPersistenceConverter::toRankDomain).toList();
        List<GameHero> heroes = heroMapper.selectList(Wrappers.lambdaQuery(CompanionHeroDO.class)
                        .eq(CompanionHeroDO::getCompanionGameId, companionGameId))
                .stream().map(CompanionPersistenceConverter::toHeroDomain).toList();
        List<GamePosition> positions = positionMapper.selectList(Wrappers.lambdaQuery(CompanionPositionDO.class)
                        .eq(CompanionPositionDO::getCompanionGameId, companionGameId))
                .stream().map(CompanionPersistenceConverter::toPositionDomain).toList();
        CompanionSkillDO skillRow = skillMapper.selectOne(Wrappers.lambdaQuery(CompanionSkillDO.class)
                .eq(CompanionSkillDO::getCompanionGameId, companionGameId)
                .last("LIMIT 1"));
        CompanionSkill skillDomain = skillRow == null ? null : CompanionPersistenceConverter.toSkillDomain(skillRow);
        return CompanionPersistenceConverter.toGameDomain(d, areas, ranks, heroes, positions, skillDomain);
    }

    private void saveChildren(Long companionGameId, CompanionGame game) {
        for (GameArea area : game.areas()) {
            CompanionGameAreaDO ad = CompanionPersistenceConverter.toAreaDO(area);
            ad.setCompanionGameId(companionGameId);
            areaMapper.insert(ad);
        }
        for (GameRank rank : game.ranks()) {
            CompanionRankDO rd = CompanionPersistenceConverter.toRankDO(rank);
            rd.setCompanionGameId(companionGameId);
            rankMapper.insert(rd);
        }
        for (GameHero hero : game.heroes()) {
            CompanionHeroDO hd = CompanionPersistenceConverter.toHeroDO(hero);
            hd.setCompanionGameId(companionGameId);
            heroMapper.insert(hd);
        }
        for (GamePosition position : game.positions()) {
            CompanionPositionDO pd = CompanionPersistenceConverter.toPositionDO(position);
            pd.setCompanionGameId(companionGameId);
            positionMapper.insert(pd);
        }
        if (game.getSkill() != null) {
            CompanionSkillDO sd = CompanionPersistenceConverter.toSkillDO(game.getSkill());
            sd.setCompanionGameId(companionGameId);
            skillMapper.insert(sd);
        }
    }

    private void deleteChildren(Long companionGameId) {
        areaMapper.delete(Wrappers.lambdaQuery(CompanionGameAreaDO.class)
                .eq(CompanionGameAreaDO::getCompanionGameId, companionGameId));
        rankMapper.delete(Wrappers.lambdaQuery(CompanionRankDO.class)
                .eq(CompanionRankDO::getCompanionGameId, companionGameId));
        heroMapper.delete(Wrappers.lambdaQuery(CompanionHeroDO.class)
                .eq(CompanionHeroDO::getCompanionGameId, companionGameId));
        positionMapper.delete(Wrappers.lambdaQuery(CompanionPositionDO.class)
                .eq(CompanionPositionDO::getCompanionGameId, companionGameId));
        skillMapper.delete(Wrappers.lambdaQuery(CompanionSkillDO.class)
                .eq(CompanionSkillDO::getCompanionGameId, companionGameId));
    }
}
