package com.novaplay.module.companion.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("companion_companion")
public class CompanionCompanionDO extends BaseEntity {
    private Long userId;
    private String companionNo;
    private String status;
    private Long studioId;
    private String intro;
    private String voiceUrl;
    private Long voiceOssId;
    private Integer genderDisplay;
    private Integer companionLevel;
    private Boolean isRecommended;
    private LocalDateTime certifiedAt;
    private LocalDateTime bannedAt;
    private String bannedReason;
    private String extJson;
}
