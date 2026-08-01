package com.novaplay.module.governance.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.GovOutboxEventDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GovOutboxEventMapper extends BaseMapper<GovOutboxEventDO> {
}
