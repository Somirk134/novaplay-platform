package com.novaplay.module.user.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.user.infrastructure.persistence.dataobject.UserRealNameApplyDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * Mapper for user_real_name_apply.
 */
@Mapper
public interface UserRealNameApplyMapper extends BaseMapper<UserRealNameApplyDO> {
}
