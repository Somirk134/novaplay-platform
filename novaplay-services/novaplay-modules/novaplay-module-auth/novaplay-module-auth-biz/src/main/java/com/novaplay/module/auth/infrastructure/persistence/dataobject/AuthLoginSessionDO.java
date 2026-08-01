package com.novaplay.module.auth.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * auth_login_session data object (003 §5.1.4).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("auth_login_session")
public class AuthLoginSessionDO extends BaseEntity {

    private Long accountId;
    private String tokenValue;
    private String deviceId;
    /** WEB / APP / ADMIN. */
    private String clientType;
    private String loginIp;
    private LocalDateTime expireAt;

    @TableField("is_active")
    private Boolean active;
}
