package com.novaplay.module.marketing.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.PointRecordDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PointRecordMapper extends BaseMapper<PointRecordDO> {
}
