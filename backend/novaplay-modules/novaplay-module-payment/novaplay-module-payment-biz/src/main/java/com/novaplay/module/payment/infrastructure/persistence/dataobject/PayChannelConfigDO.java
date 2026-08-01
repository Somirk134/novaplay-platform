package com.novaplay.module.payment.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pay_channel_config")
public class PayChannelConfigDO extends BaseEntity {

    private String channel;
    private String appId;
    private String configJson;
    private String status;
}
