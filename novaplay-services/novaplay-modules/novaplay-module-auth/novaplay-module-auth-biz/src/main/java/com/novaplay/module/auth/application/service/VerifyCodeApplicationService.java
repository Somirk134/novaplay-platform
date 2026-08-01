package com.novaplay.module.auth.application.service;

import cn.hutool.core.util.RandomUtil;
import com.novaplay.common.cache.CacheService;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.auth.application.command.SendVerifyCodeCommand;
import com.novaplay.module.auth.application.support.AuthCacheKeys;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import com.novaplay.module.auth.domain.enums.ReceiverType;
import com.novaplay.module.auth.domain.gateway.EmailGateway;
import com.novaplay.module.auth.domain.gateway.SmsGateway;
import com.novaplay.module.auth.domain.model.VerificationCode;
import com.novaplay.module.auth.domain.model.vo.EmailAddress;
import com.novaplay.module.auth.domain.model.vo.PhoneNumber;
import com.novaplay.module.auth.domain.repository.VerifyCodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Verify code sending use case: captcha guard, per-receiver rate limit,
 * Redis hot copy for validation, channel dispatch and DB audit trail.
 */
@Service
@RequiredArgsConstructor
public class VerifyCodeApplicationService {

    private static final int CODE_LENGTH = 6;

    private final CaptchaApplicationService captchaApplicationService;
    private final CacheService cacheService;
    private final SmsGateway smsGateway;
    private final EmailGateway emailGateway;
    private final VerifyCodeRepository verifyCodeRepository;
    private final Clock clock;

    @Transactional
    public void send(SendVerifyCodeCommand command) {
        captchaApplicationService.verify(command.captchaId(), command.captchaCode());
        String receiver = normalizeReceiver(command);
        String limitKey = AuthCacheKeys.verifyLimit(receiver);
        if (cacheService.exists(limitKey)) {
            throw new BusinessException(AuthErrorCode.VERIFY_CODE_TOO_FREQUENT);
        }
        cacheService.set(limitKey, "1", AuthCacheKeys.VERIFY_SEND_INTERVAL);

        String code = RandomUtil.randomNumbers(CODE_LENGTH);
        cacheService.set(AuthCacheKeys.verifyCode(command.bizType(), receiver),
                code, AuthCacheKeys.VERIFY_CODE_TTL);

        if (command.receiverType() == ReceiverType.PHONE) {
            smsGateway.sendVerifyCode(PhoneNumber.of(receiver), command.bizType(), code);
        } else {
            emailGateway.sendVerifyCode(EmailAddress.of(receiver), command.bizType(), code);
        }
        LocalDateTime now = LocalDateTime.now(clock);
        verifyCodeRepository.save(VerificationCode.issue(
                receiver, command.receiverType(), code, command.bizType(),
                now.plus(AuthCacheKeys.VERIFY_CODE_TTL), command.sendIp()));
    }

    private String normalizeReceiver(SendVerifyCodeCommand command) {
        return command.receiverType() == ReceiverType.PHONE
                ? PhoneNumber.of(command.receiver()).value()
                : EmailAddress.of(command.receiver()).value();
    }
}
