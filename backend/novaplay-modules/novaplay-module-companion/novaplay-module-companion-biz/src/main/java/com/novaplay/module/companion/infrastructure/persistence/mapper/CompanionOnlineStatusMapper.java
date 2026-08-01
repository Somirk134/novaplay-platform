package com.novaplay.module.companion.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionOnlineStatusDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CompanionOnlineStatusMapper extends BaseMapper<CompanionOnlineStatusDO> {
}
