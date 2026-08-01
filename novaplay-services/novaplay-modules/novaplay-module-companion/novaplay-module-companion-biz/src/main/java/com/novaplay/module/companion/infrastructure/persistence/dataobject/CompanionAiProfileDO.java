package com.novaplay.module.companion.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("companion_ai_profile")
public class CompanionAiProfileDO extends BaseEntity {
    private Long companionId;
    private String profileVersion;
    private String featureVector;
    private String tagScores;
    private String matchScoreFactors;
    private LocalDateTime lastComputedAt;
    private String computeSource;
}
