package com.novaplay.module.governance.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.GovReportEvidenceDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GovReportEvidenceMapper extends BaseMapper<GovReportEvidenceDO> {
}
