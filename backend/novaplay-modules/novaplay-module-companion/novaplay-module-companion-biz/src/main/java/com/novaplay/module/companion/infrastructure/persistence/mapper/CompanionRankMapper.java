package com.novaplay.module.companion.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionRankDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CompanionRankMapper extends BaseMapper<CompanionRankDO> {
}
