package com.novaplay.module.user.domain.repository;

import com.novaplay.common.pojo.PageQuery;
import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.user.domain.model.Favorite;

/**
 * Companion favorite repository (user_favorite).
 */
public interface FavoriteRepository {

    boolean exists(Long userId, Long companionId);

    long countByUserId(Long userId);

    /**
     * Favorites of the user, newest first.
     */
    PageResult<Favorite> pageByUserId(Long userId, PageQuery query);

    Favorite save(Favorite favorite);

    /**
     * Logical delete of the favorite pair.
     */
    void remove(Long userId, Long companionId);
}
