package com.novaplay.module.auth.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * auth_account data object (003 §5.1.1).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("auth_account")
public class AuthAccountDO extends BaseEntity {

    /** Phone AES ciphertext. */
    private String phoneEnc;
    /** Deterministic phone hash for lookup. */
    private String phoneHash;
    /** Email AES ciphertext. */
    private String emailEnc;
    /** Deterministic email hash for lookup. */
    private String emailHash;
    /** NORMAL / BANNED / DEACTIVATED. */
    private String status;
    /** PHONE / EMAIL / WECHAT / QQ. */
    private String registerSource;
    private String registerIp;
    private LocalDateTime lastLoginAt;
    private String lastLoginIp;
    private String extJson;
}
