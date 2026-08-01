package com.novaplay.module.marketing.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mkt_point_account")
public class PointAccountDO extends BaseEntity {

    private Long userId;
    private Long availablePoints;
    private Long frozenPoints;
    private Long totalEarned;
    private Long totalSpent;
    private String status;

}
