package com.novaplay.module.marketing.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mkt_checkin_record")
public class CheckInRecordDO extends BaseEntity {

    private Long userId;
    private java.time.LocalDate checkinDate;
    private Integer continuousDays;
    private String rewardType;
    private String rewardValue;
    private Integer rewarded;

}
