package com.novaplay.module.user.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.user.infrastructure.persistence.dataobject.UserDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * Mapper for user_user.
 */
@Mapper
public interface UserMapper extends BaseMapper<UserDO> {
}
