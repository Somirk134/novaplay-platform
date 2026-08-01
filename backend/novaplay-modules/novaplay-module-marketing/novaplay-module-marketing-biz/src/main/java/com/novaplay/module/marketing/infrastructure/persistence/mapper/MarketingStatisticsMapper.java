package com.novaplay.module.marketing.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.MarketingStatisticsDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MarketingStatisticsMapper extends BaseMapper<MarketingStatisticsDO> {
}
