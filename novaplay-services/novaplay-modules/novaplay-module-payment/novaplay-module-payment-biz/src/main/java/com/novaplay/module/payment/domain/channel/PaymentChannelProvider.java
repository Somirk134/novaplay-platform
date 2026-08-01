package com.novaplay.module.payment.domain.channel;

import com.novaplay.module.payment.domain.channel.dto.ChannelPayRequest;
import com.novaplay.module.payment.domain.channel.dto.ChannelPayResponse;
import com.novaplay.module.payment.domain.enums.PayChannel;

public interface PaymentChannelProvider {

    PayChannel channel();

    ChannelPayResponse pay(ChannelPayRequest request);

    ChannelPayResponse refund(ChannelPayRequest request);

    boolean verifyNotify(String notifyBody, String signature);
}
