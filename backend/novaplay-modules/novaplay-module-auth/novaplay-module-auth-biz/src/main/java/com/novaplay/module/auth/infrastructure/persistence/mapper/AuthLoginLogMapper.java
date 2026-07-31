package com.novaplay.module.auth.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.auth.infrastructure.persistence.dataobject.AuthLoginLogDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * Mapper for auth_login_log.
 */
@Mapper
public interface AuthLoginLogMapper extends BaseMapper<AuthLoginLogDO> {
}
