package com.novaplay.module.auth.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.auth.infrastructure.persistence.dataobject.AuthThirdPartyBindDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * Mapper for auth_third_party_bind.
 */
@Mapper
public interface AuthThirdPartyBindMapper extends BaseMapper<AuthThirdPartyBindDO> {
}
