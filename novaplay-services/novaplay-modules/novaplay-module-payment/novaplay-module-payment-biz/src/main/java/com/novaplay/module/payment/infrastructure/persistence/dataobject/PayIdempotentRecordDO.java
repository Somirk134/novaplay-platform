package com.novaplay.module.payment.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pay_idempotent_record")
public class PayIdempotentRecordDO extends BaseEntity {

    private String idempotentKey;
    private String bizType;
    private String resultJson;
    private LocalDateTime expireAt;
}
