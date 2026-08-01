package com.novaplay.module.user.application.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.user.application.assembler.UserAssembler;
import com.novaplay.module.user.application.dto.FavoriteDTO;
import com.novaplay.module.user.application.query.FavoriteListQuery;
import com.novaplay.module.user.application.support.UserFinder;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import com.novaplay.module.user.domain.model.Favorite;
import com.novaplay.module.user.domain.model.User;
import com.novaplay.module.user.domain.repository.FavoriteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Companion favorite use cases (收藏系统): favorite, unfavorite, list and
 * count. Backed by user_favorite.
 */
@Service
@RequiredArgsConstructor
public class FavoriteApplicationService {

    private final FavoriteRepository favoriteRepository;
    private final UserFinder userFinder;
    private final UserAssembler userAssembler;

    /**
     * 收藏陪玩.
     */
    @Transactional(rollbackFor = Exception.class)
    public void favorite(Long userId, Long companionId) {
        User user = userFinder.loadUser(userId);
        user.assertActive();
        if (favoriteRepository.exists(userId, companionId)) {
            throw new BusinessException(UserErrorCode.ALREADY_FAVORITED);
        }
        favoriteRepository.save(Favorite.of(userId, companionId));
    }

    /**
     * 取消收藏.
     */
    @Transactional(rollbackFor = Exception.class)
    public void unfavorite(Long userId, Long companionId) {
        if (!favoriteRepository.exists(userId, companionId)) {
            throw new BusinessException(UserErrorCode.FAVORITE_NOT_FOUND);
        }
        favoriteRepository.remove(userId, companionId);
    }

    /**
     * 收藏列表.
     */
    public PageResult<FavoriteDTO> list(Long userId, FavoriteListQuery query) {
        PageResult<Favorite> page = favoriteRepository.pageByUserId(userId, query);
        return PageResult.of(
                page.getList().stream().map(userAssembler::toFavoriteDTO).toList(),
                page.getTotal(), page.getPageNum(), page.getPageSize());
    }

    /**
     * 收藏统计.
     */
    public long count(Long userId) {
        return favoriteRepository.countByUserId(userId);
    }
}
