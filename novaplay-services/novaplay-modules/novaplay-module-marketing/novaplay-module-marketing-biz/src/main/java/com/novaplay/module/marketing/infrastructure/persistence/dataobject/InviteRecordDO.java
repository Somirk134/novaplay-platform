package com.novaplay.module.marketing.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mkt_invite_record")
public class InviteRecordDO extends BaseEntity {

    private Long inviterId;
    private Long inviteeId;
    private String inviteCode;
    private String channel;
    private String status;
    private java.time.LocalDateTime invitedAt;
    private java.time.LocalDateTime acceptedAt;
    private String rewardStatus;

}
