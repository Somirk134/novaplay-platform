package com.novaplay.module.auth.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.auth.infrastructure.persistence.dataobject.AuthDeviceDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * Mapper for auth_device.
 */
@Mapper
public interface AuthDeviceMapper extends BaseMapper<AuthDeviceDO> {
}
