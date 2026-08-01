package com.novaplay.module.marketing.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mkt_membership")
public class MembershipDO extends BaseEntity {

    private Long userId;
    private String levelCode;
    private String status;
    private java.time.LocalDateTime startAt;
    private java.time.LocalDateTime endAt;
    private Integer autoRenew;
    private String privilegesSnapshot;
    private String sourceOrderNo;

}
