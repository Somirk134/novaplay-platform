package com.novaplay.module.operation.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.HomeModuleDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HomeModuleMapper extends BaseMapper<HomeModuleDO> {
}
