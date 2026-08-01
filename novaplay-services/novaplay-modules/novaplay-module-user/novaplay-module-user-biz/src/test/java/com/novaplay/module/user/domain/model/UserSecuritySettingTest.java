package com.novaplay.module.user.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * UserSecuritySetting aggregate rules for pay/withdraw passwords.
 */
class UserSecuritySettingTest {

    @Test
    @DisplayName("defaults have both passwords unset")
    void defaults() {
        UserSecuritySetting setting = UserSecuritySetting.defaultsFor(1L);
        assertThat(setting.isPayPasswordSet()).isFalse();
        assertThat(setting.isWithdrawPasswordSet()).isFalse();
    }

    @Test
    @DisplayName("setPayPassword rejects duplicate setup")
    void setPayPassword_twice() {
        UserSecuritySetting setting = UserSecuritySetting.defaultsFor(1L);
        setting.setPayPassword("hash");
        BusinessException ex = assertThrows(BusinessException.class,
                () -> setting.setPayPassword("hash2"));
        assertThat(ex.getCode()).isEqualTo(UserErrorCode.PAY_PASSWORD_ALREADY_SET.getCode());
    }

    @Test
    @DisplayName("changePayPassword requires prior setup")
    void changePayPassword_notSet() {
        UserSecuritySetting setting = UserSecuritySetting.defaultsFor(1L);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> setting.changePayPassword("hash"));
        assertThat(ex.getCode()).isEqualTo(UserErrorCode.PAY_PASSWORD_NOT_SET.getCode());
    }
}
