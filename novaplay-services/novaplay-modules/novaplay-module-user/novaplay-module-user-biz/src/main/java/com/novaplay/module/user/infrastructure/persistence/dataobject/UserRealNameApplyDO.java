package com.novaplay.module.user.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * user_real_name_apply data object (003 §5.2). Sensitive columns hold
 * AES ciphertext plus a deterministic hash for uniqueness lookups.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_real_name_apply")
public class UserRealNameApplyDO extends BaseEntity {

    private Long userId;
    /** Real name AES ciphertext. */
    private String realNameEnc;
    /** ID card AES ciphertext. */
    private String idCardEnc;
    /** Deterministic ID card hash (uk with deleted). */
    private String idCardHash;
    private String faceVerifyId;
    private String faceVerifyResult;
    /** PENDING / APPROVED / REJECTED. */
    private String status;
    private Long auditTaskId;
    private String rejectReason;
    private LocalDateTime approvedAt;
}
