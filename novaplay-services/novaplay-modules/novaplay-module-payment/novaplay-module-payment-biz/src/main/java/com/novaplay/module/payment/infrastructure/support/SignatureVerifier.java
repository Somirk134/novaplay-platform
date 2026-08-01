package com.novaplay.module.payment.infrastructure.support;

import com.novaplay.module.payment.domain.channel.PaymentChannelStrategy;
import com.novaplay.module.payment.domain.enums.PayChannel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class SignatureVerifier {

    private final PaymentChannelStrategy channelStrategy;

    public boolean verify(PayChannel channel, String notifyBody, String signature) {
        if (!StringUtils.hasText(notifyBody) || !StringUtils.hasText(signature)) {
            return false;
        }
        return channelStrategy.verifyNotify(channel, notifyBody, signature);
    }
}
