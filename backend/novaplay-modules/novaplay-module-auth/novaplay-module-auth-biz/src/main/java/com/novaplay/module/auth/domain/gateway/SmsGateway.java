package com.novaplay.module.auth.domain.gateway;

import com.novaplay.module.auth.domain.enums.VerifyCodeBizType;
import com.novaplay.module.auth.domain.model.vo.PhoneNumber;

/**
 * SMS delivery port. Reserved abstraction: no real SMS vendor is
 * connected in this phase (a no-op adapter logs the send request).
 */
public interface SmsGateway {

    /**
     * Deliver a verification code to the phone for the given business type.
     */
    void sendVerifyCode(PhoneNumber phone, VerifyCodeBizType bizType, String code);
}
