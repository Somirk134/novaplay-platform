package com.novaplay.module.auth.infrastructure.gateway;

import com.novaplay.module.auth.domain.enums.VerifyCodeBizType;
import com.novaplay.module.auth.domain.gateway.EmailGateway;
import com.novaplay.module.auth.domain.model.vo.EmailAddress;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Development stand-in for the email channel: logs instead of sending.
 * Replace with a real mail sender adapter in production.
 */
@Slf4j
@Component
public class NoopEmailGateway implements EmailGateway {

    @Override
    public void sendVerifyCode(EmailAddress email, VerifyCodeBizType bizType, String code) {
        log.info("[NoopEmailGateway] send {} verify code to {} (code hidden in prod), code={}",
                bizType, email.masked(), code);
    }
}
