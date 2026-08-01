package com.novaplay.module.user.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.user.infrastructure.persistence.dataobject.UserSecuritySettingDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * Mapper for user_security_setting.
 */
@Mapper
public interface UserSecuritySettingMapper extends BaseMapper<UserSecuritySettingDO> {
}
