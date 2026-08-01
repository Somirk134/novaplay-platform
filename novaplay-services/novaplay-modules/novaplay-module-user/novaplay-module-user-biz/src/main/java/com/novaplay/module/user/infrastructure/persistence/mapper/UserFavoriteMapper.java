package com.novaplay.module.user.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.user.infrastructure.persistence.dataobject.UserFavoriteDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * Mapper for user_favorite.
 */
@Mapper
public interface UserFavoriteMapper extends BaseMapper<UserFavoriteDO> {
}
