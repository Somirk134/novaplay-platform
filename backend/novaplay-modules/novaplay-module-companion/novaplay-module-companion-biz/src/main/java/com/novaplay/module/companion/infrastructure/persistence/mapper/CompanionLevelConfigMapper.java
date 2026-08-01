package com.novaplay.module.companion.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionLevelConfigDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CompanionLevelConfigMapper extends BaseMapper<CompanionLevelConfigDO> {
}
