package com.novaplay.module.payment.domain.channel;

import com.novaplay.module.payment.domain.channel.dto.ChannelPayRequest;
import com.novaplay.module.payment.domain.channel.dto.ChannelPayResponse;
import com.novaplay.module.payment.domain.enums.PayChannel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AlipayPaymentProvider implements PaymentChannelProvider {

    @Override
    public PayChannel channel() {
        return PayChannel.ALIPAY;
    }

    @Override
    public ChannelPayResponse pay(ChannelPayRequest request) {
        log.debug("Alipay pay paymentNo={}, amount={}", request.getPaymentNo(), request.getAmount());
        return ChannelPayResponse.builder()
                .success(true)
                .channelTradeNo("ALI" + request.getPaymentNo())
                .payInfo("alipay://pay?no=" + request.getPaymentNo())
                .build();
    }

    @Override
    public ChannelPayResponse refund(ChannelPayRequest request) {
        log.debug("Alipay refund refundNo={}, amount={}", request.getRefundNo(), request.getAmount());
        return ChannelPayResponse.builder()
                .success(true)
                .channelRefundNo("ALIR" + request.getRefundNo())
                .build();
    }

    @Override
    public boolean verifyNotify(String notifyBody, String signature) {
        return notifyBody != null && signature != null;
    }
}
