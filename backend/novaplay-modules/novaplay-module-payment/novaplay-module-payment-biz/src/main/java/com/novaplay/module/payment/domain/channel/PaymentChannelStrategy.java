package com.novaplay.module.payment.domain.channel;

import com.novaplay.module.payment.domain.channel.dto.ChannelPayRequest;
import com.novaplay.module.payment.domain.channel.dto.ChannelPayResponse;
import com.novaplay.module.payment.domain.enums.PayChannel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PaymentChannelStrategy {

    private final PaymentChannelFactory channelFactory;

    public ChannelPayResponse pay(PayChannel channel, ChannelPayRequest request) {
        return channelFactory.getProvider(channel).pay(request);
    }

    public ChannelPayResponse refund(PayChannel channel, ChannelPayRequest request) {
        return channelFactory.getProvider(channel).refund(request);
    }

    public boolean verifyNotify(PayChannel channel, String notifyBody, String signature) {
        return channelFactory.getProvider(channel).verifyNotify(notifyBody, signature);
    }
}
