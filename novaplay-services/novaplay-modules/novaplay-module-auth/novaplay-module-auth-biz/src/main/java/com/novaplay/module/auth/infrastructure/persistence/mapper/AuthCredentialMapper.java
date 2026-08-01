package com.novaplay.module.auth.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.auth.infrastructure.persistence.dataobject.AuthCredentialDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * Mapper for auth_credential.
 */
@Mapper
public interface AuthCredentialMapper extends BaseMapper<AuthCredentialDO> {
}
