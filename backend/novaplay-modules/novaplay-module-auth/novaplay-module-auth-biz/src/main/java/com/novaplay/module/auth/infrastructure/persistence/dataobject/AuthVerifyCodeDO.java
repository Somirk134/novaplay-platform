package com.novaplay.module.auth.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * auth_verify_code data object (003 §5.1.7).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("auth_verify_code")
public class AuthVerifyCodeDO extends BaseEntity {

    /** Masked phone / email receiver. */
    private String receiver;
    /** PHONE / EMAIL. */
    private String receiverType;
    private String code;
    /** LOGIN / REGISTER / RESET / BIND. */
    private String bizType;
    private LocalDateTime expireAt;

    @TableField("is_used")
    private Boolean used;

    private String sendIp;
}
