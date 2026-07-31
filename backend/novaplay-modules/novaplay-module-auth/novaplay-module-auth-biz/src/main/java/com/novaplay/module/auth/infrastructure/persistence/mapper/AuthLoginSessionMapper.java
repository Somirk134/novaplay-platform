package com.novaplay.module.auth.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.auth.infrastructure.persistence.dataobject.AuthLoginSessionDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * Mapper for auth_login_session.
 */
@Mapper
public interface AuthLoginSessionMapper extends BaseMapper<AuthLoginSessionDO> {
}
