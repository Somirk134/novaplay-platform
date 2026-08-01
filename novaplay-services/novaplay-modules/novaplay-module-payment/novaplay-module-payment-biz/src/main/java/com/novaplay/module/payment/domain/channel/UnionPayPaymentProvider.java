package com.novaplay.module.payment.domain.channel;

import com.novaplay.module.payment.domain.channel.dto.ChannelPayRequest;
import com.novaplay.module.payment.domain.channel.dto.ChannelPayResponse;
import com.novaplay.module.payment.domain.enums.PayChannel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UnionPayPaymentProvider implements PaymentChannelProvider {

    @Override
    public PayChannel channel() {
        return PayChannel.COMBO;
    }

    @Override
    public ChannelPayResponse pay(ChannelPayRequest request) {
        log.debug("UnionPay reserved stub paymentNo={}", request.getPaymentNo());
        return ChannelPayResponse.builder()
                .success(false)
                .errorMessage("UnionPay channel not implemented")
                .build();
    }

    @Override
    public ChannelPayResponse refund(ChannelPayRequest request) {
        log.debug("UnionPay reserved stub refundNo={}", request.getRefundNo());
        return ChannelPayResponse.builder()
                .success(false)
                .errorMessage("UnionPay channel not implemented")
                .build();
    }

    @Override
    public boolean verifyNotify(String notifyBody, String signature) {
        return false;
    }
}
