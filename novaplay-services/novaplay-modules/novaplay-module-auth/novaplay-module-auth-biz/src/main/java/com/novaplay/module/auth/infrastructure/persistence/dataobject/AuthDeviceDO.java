package com.novaplay.module.auth.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * auth_device data object (003 §5.1.6).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("auth_device")
public class AuthDeviceDO extends BaseEntity {

    private Long accountId;
    private String deviceId;
    private String deviceName;
    /** IOS / ANDROID / WEB / PC. */
    private String deviceType;
    private LocalDateTime lastActiveAt;

    @TableField("is_trusted")
    private Boolean trusted;
}
