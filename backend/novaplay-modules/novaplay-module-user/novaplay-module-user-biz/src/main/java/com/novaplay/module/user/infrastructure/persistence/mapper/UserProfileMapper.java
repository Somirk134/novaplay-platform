package com.novaplay.module.user.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.user.infrastructure.persistence.dataobject.UserProfileDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * Mapper for user_profile.
 */
@Mapper
public interface UserProfileMapper extends BaseMapper<UserProfileDO> {
}
