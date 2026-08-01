package com.novaplay.module.user.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * user_security_setting data object (003 §5.2.5).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_security_setting")
public class UserSecuritySettingDO extends BaseEntity {

    private Long userId;
    private String payPasswordHash;
    private String withdrawPasswordHash;
    private Boolean payPasswordSet;
    private Boolean withdrawPasswordSet;
}
