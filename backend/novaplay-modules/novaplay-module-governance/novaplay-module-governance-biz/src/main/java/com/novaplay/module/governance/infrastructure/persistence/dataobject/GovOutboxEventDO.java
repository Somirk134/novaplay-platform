package com.novaplay.module.governance.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("gov_outbox_event")
public class GovOutboxEventDO extends BaseEntity {
    private String eventId;
    private String eventType;
    private String routingKey;
    private String payloadJson;
    private String aggregateType;
    private Long aggregateId;
    private String status;
    private Integer retryCount;
    private LocalDateTime nextRetryAt;
    private LocalDateTime sentAt;
    private String lastError;
}
