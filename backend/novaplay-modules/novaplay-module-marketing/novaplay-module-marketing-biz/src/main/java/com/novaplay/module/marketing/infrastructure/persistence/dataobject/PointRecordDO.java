package com.novaplay.module.marketing.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mkt_point_record")
public class PointRecordDO extends BaseEntity {

    private Long accountId;
    private Long userId;
    private String changeType;
    private Long points;
    private Long balanceAfter;
    private String bizType;
    private String bizId;
    private java.time.LocalDateTime expireAt;
    private String idempotentKey;

}
