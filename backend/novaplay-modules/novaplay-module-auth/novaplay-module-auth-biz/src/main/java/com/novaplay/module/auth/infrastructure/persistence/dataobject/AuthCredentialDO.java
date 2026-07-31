package com.novaplay.module.auth.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * auth_credential data object (003 §5.1.2).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("auth_credential")
public class AuthCredentialDO extends BaseEntity {

    private Long accountId;
    /** PASSWORD / PAY_PASSWORD. */
    private String credentialType;
    /** BCrypt hash. */
    private String passwordHash;
    /** Extra salt reserved by 003; BCrypt embeds its own. */
    private String salt;
    private LocalDateTime expireAt;
}
