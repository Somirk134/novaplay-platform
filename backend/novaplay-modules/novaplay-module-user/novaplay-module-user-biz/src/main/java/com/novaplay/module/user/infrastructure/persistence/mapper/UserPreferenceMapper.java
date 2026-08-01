package com.novaplay.module.user.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.user.infrastructure.persistence.dataobject.UserPreferenceDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * Mapper for user_preference.
 */
@Mapper
public interface UserPreferenceMapper extends BaseMapper<UserPreferenceDO> {
}
