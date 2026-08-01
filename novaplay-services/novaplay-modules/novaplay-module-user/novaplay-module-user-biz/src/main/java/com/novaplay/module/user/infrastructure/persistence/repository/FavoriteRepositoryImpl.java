package com.novaplay.module.user.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novaplay.common.pojo.PageQuery;
import com.novaplay.common.pojo.PageResult;
import com.novaplay.framework.mybatis.support.PageUtils;
import com.novaplay.module.user.domain.model.Favorite;
import com.novaplay.module.user.domain.repository.FavoriteRepository;
import com.novaplay.module.user.infrastructure.persistence.dataobject.UserFavoriteDO;
import com.novaplay.module.user.infrastructure.persistence.mapper.UserFavoriteMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;

/**
 * Companion favorite repository backed by user_favorite; removal is a
 * logical delete honoring uk(user_id, companion_id, deleted).
 */
@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class FavoriteRepositoryImpl implements FavoriteRepository {

    private final UserFavoriteMapper favoriteMapper;

    @Override
    public boolean exists(Long userId, Long companionId) {
        return favoriteMapper.exists(Wrappers.lambdaQuery(UserFavoriteDO.class)
                .eq(UserFavoriteDO::getUserId, userId)
                .eq(UserFavoriteDO::getCompanionId, companionId));
    }

    @Override
    public long countByUserId(Long userId) {
        return favoriteMapper.selectCount(Wrappers.lambdaQuery(UserFavoriteDO.class)
                .eq(UserFavoriteDO::getUserId, userId));
    }

    @Override
    public PageResult<Favorite> pageByUserId(Long userId, PageQuery query) {
        Page<UserFavoriteDO> page = favoriteMapper.selectPage(
                PageUtils.toPage(query),
                Wrappers.lambdaQuery(UserFavoriteDO.class)
                        .eq(UserFavoriteDO::getUserId, userId)
                        .orderByDesc(UserFavoriteDO::getId));
        return PageUtils.toResult(page, this::toDomain);
    }

    @Override
    public Favorite save(Favorite favorite) {
        UserFavoriteDO favoriteDO = new UserFavoriteDO();
        favoriteDO.setUserId(favorite.getUserId());
        favoriteDO.setCompanionId(favorite.getCompanionId());
        favoriteMapper.insert(favoriteDO);
        return toDomain(favoriteMapper.selectById(favoriteDO.getId()));
    }

    @Override
    public void remove(Long userId, Long companionId) {
        favoriteMapper.delete(Wrappers.lambdaQuery(UserFavoriteDO.class)
                .eq(UserFavoriteDO::getUserId, userId)
                .eq(UserFavoriteDO::getCompanionId, companionId));
    }

    private Favorite toDomain(UserFavoriteDO d) {
        return Favorite.builder()
                .id(d.getId())
                .userId(d.getUserId())
                .companionId(d.getCompanionId())
                .createdAt(d.getCreateTime())
                .build();
    }
}
