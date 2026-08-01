package com.novaplay.module.operation.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_prize_stock")
public class PrizeStockDO extends BaseEntity {
    private Long prizeId;
    private Integer totalStock;
    private Integer remainStock;
    private Integer lockedStock;
}
