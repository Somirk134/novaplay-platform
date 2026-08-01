package com.novaplay.module.user.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalTime;

/**
 * user_preference data object (003 §5.2): notification switches,
 * do-not-disturb window and the privacy settings JSON column.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_preference")
public class UserPreferenceDO extends BaseEntity {

    private Long userId;
    private Boolean notifyOrder;
    private Boolean notifyActivity;
    private Boolean notifySocial;
    private LocalTime dndStartTime;
    private LocalTime dndEndTime;
    /** JSON of PrivacySettings. */
    private String privacySettings;
}
