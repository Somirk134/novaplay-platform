package com.novaplay.module.auth.domain.gateway;

import com.novaplay.module.auth.domain.enums.VerifyCodeBizType;
import com.novaplay.module.auth.domain.model.vo.EmailAddress;

/**
 * Email delivery port. Reserved abstraction: no real mail server is
 * connected in this phase (a no-op adapter logs the send request).
 */
public interface EmailGateway {

    /**
     * Deliver a verification code to the mailbox for the given business type.
     */
    void sendVerifyCode(EmailAddress email, VerifyCodeBizType bizType, String code);
}
