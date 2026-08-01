package com.novaplay.module.marketing.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mkt_outbox_event")
public class MarketingOutboxEventDO extends BaseEntity {

    private String eventId;
    private String aggregateType;
    private String aggregateId;
    private String eventType;
    private String routingKey;
    private String payload;
    private String status;
    private Integer retryCount;
    private java.time.LocalDateTime nextRetryAt;
    private java.time.LocalDateTime sentAt;
    private String lastError;

}
