package com.novaplay.module.companion.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionAiProfileDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CompanionAiProfileMapper extends BaseMapper<CompanionAiProfileDO> {
}
