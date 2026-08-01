package com.novaplay.module.auth.domain.model;

import com.novaplay.module.auth.domain.enums.ReceiverType;
import com.novaplay.module.auth.domain.enums.VerifyCodeBizType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Verify code record (auth_verify_code). Redis is the primary check
 * store; this record keeps the audit trail per 003 §5.1.7.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class VerificationCode {

    private Long id;
    private String receiver;
    private ReceiverType receiverType;
    private String code;
    private VerifyCodeBizType bizType;
    private LocalDateTime expireAt;
    private boolean used;
    private String sendIp;

    public static VerificationCode issue(String receiver, ReceiverType receiverType, String code,
                                         VerifyCodeBizType bizType, LocalDateTime expireAt, String sendIp) {
        return VerificationCode.builder()
                .receiver(receiver)
                .receiverType(receiverType)
                .code(code)
                .bizType(bizType)
                .expireAt(expireAt)
                .used(false)
                .sendIp(sendIp)
                .build();
    }

    public boolean isUsable(LocalDateTime now) {
        return !used && expireAt != null && expireAt.isAfter(now);
    }

    public void markUsed() {
        this.used = true;
    }
}
