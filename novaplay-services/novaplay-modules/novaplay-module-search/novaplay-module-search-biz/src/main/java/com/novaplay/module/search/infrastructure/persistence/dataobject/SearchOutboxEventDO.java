package com.novaplay.module.search.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("search_outbox_event")
public class SearchOutboxEventDO extends BaseEntity {
    private String eventId;
    private String eventType;
    private String routingKey;
    private String payloadJson;
    private String status;
    private Integer retryCount;
    private java.time.LocalDateTime nextRetryAt;
    private java.time.LocalDateTime sentAt;
    private String errorMessage;
}
