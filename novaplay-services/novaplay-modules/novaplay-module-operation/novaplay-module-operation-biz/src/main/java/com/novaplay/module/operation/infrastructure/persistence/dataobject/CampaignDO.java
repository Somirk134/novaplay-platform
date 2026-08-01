package com.novaplay.module.operation.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_campaign")
public class CampaignDO extends BaseEntity {
    private String campaignCode;
    private String title;
    private String description;
    private String campaignType;
    private String coverUrl;
    private java.time.LocalDateTime startAt;
    private java.time.LocalDateTime endAt;
    private String status;
    private Long participantCount;
    private String ruleSummary;
    private String extJson;
}
