package com.novaplay.module.auth.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.auth.infrastructure.persistence.dataobject.AuthAccountDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * Mapper for auth_account.
 */
@Mapper
public interface AuthAccountMapper extends BaseMapper<AuthAccountDO> {
}
