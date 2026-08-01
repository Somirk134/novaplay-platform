package com.novaplay.module.user.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.user.infrastructure.persistence.dataobject.UserDeactivateApplyDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * Mapper for user_deactivate_apply.
 */
@Mapper
public interface UserDeactivateApplyMapper extends BaseMapper<UserDeactivateApplyDO> {
}
