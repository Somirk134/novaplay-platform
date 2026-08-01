package com.novaplay.module.operation.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.OperationOutboxEventDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OperationOutboxEventMapper extends BaseMapper<OperationOutboxEventDO> {
}
