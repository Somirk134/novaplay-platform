package com.novaplay.module.marketing.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mkt_statistics")
public class MarketingStatisticsDO extends BaseEntity {

    private String statDimension;
    private String statKey;
    private String metricCode;
    private Long metricValue;
    private java.time.LocalDate statDate;

}
