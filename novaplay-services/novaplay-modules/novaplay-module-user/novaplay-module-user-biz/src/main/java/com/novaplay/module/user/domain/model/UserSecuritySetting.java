package com.novaplay.module.user.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Security settings entity (user_security_setting, 003 §5.2.5): pay and
 * withdraw password hashes with set flags. Hashes are never exposed.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class UserSecuritySetting {

    private Long id;
    private Long userId;
    private String payPasswordHash;
    private String withdrawPasswordHash;
    private boolean payPasswordSet;
    private boolean withdrawPasswordSet;

    public static UserSecuritySetting defaultsFor(Long userId) {
        return UserSecuritySetting.builder()
                .userId(userId)
                .payPasswordSet(false)
                .withdrawPasswordSet(false)
                .build();
    }

    public void setPayPassword(String hash) {
        if (payPasswordSet) {
            throw new BusinessException(UserErrorCode.PAY_PASSWORD_ALREADY_SET);
        }
        this.payPasswordHash = hash;
        this.payPasswordSet = true;
    }

    public void changePayPassword(String hash) {
        if (!payPasswordSet) {
            throw new BusinessException(UserErrorCode.PAY_PASSWORD_NOT_SET);
        }
        this.payPasswordHash = hash;
    }

    public void setWithdrawPassword(String hash) {
        if (withdrawPasswordSet) {
            throw new BusinessException(UserErrorCode.WITHDRAW_PASSWORD_ALREADY_SET);
        }
        this.withdrawPasswordHash = hash;
        this.withdrawPasswordSet = true;
    }

    public void changeWithdrawPassword(String hash) {
        if (!withdrawPasswordSet) {
            throw new BusinessException(UserErrorCode.WITHDRAW_PASSWORD_NOT_SET);
        }
        this.withdrawPasswordHash = hash;
    }
}
