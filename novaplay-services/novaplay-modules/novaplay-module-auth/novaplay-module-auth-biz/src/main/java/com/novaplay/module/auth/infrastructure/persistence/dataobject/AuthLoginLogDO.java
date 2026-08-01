package com.novaplay.module.auth.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * auth_login_log data object (003 §5.1.5).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("auth_login_log")
public class AuthLoginLogDO extends BaseEntity {

    private Long accountId;
    /** PASSWORD / SMS / EMAIL / THIRD_PARTY. */
    private String loginType;
    private String loginIp;
    private String loginLocation;
    private String deviceInfo;
    /** SUCCESS / FAILURE. */
    private String result;
    private String failReason;
}
