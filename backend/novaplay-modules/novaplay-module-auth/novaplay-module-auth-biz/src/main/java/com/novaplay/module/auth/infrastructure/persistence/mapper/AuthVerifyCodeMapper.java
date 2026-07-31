package com.novaplay.module.auth.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.auth.infrastructure.persistence.dataobject.AuthVerifyCodeDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * Mapper for auth_verify_code.
 */
@Mapper
public interface AuthVerifyCodeMapper extends BaseMapper<AuthVerifyCodeDO> {
}
