package com.novaplay.module.payment.domain.channel;

import com.novaplay.module.payment.domain.channel.dto.ChannelPayRequest;
import com.novaplay.module.payment.domain.channel.dto.ChannelPayResponse;
import com.novaplay.module.payment.domain.enums.PayChannel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class WeChatPaymentProvider implements PaymentChannelProvider {

    @Override
    public PayChannel channel() {
        return PayChannel.WECHAT;
    }

    @Override
    public ChannelPayResponse pay(ChannelPayRequest request) {
        log.debug("WeChat pay paymentNo={}, amount={}", request.getPaymentNo(), request.getAmount());
        return ChannelPayResponse.builder()
                .success(true)
                .channelTradeNo("WX" + request.getPaymentNo())
                .payInfo("wechat://pay?no=" + request.getPaymentNo())
                .build();
    }

    @Override
    public ChannelPayResponse refund(ChannelPayRequest request) {
        log.debug("WeChat refund refundNo={}, amount={}", request.getRefundNo(), request.getAmount());
        return ChannelPayResponse.builder()
                .success(true)
                .channelRefundNo("WXR" + request.getRefundNo())
                .build();
    }

    @Override
    public boolean verifyNotify(String notifyBody, String signature) {
        return notifyBody != null && signature != null;
    }
}
