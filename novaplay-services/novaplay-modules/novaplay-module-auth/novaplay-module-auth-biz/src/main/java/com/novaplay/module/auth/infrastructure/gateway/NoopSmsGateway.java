package com.novaplay.module.auth.infrastructure.gateway;

import com.novaplay.module.auth.domain.enums.VerifyCodeBizType;
import com.novaplay.module.auth.domain.gateway.SmsGateway;
import com.novaplay.module.auth.domain.model.vo.PhoneNumber;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Development stand-in for the SMS channel: logs instead of sending.
 * Replace with a real provider adapter (Aliyun SMS etc.) in production.
 */
@Slf4j
@Component
public class NoopSmsGateway implements SmsGateway {

    @Override
    public void sendVerifyCode(PhoneNumber phone, VerifyCodeBizType bizType, String code) {
        log.info("[NoopSmsGateway] send {} verify code to {} (code hidden in prod), code={}",
                bizType, phone.masked(), code);
    }
}
