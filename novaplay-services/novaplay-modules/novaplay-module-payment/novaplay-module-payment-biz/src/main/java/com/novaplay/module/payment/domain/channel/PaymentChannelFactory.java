package com.novaplay.module.payment.domain.channel;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.payment.domain.enums.PayChannel;
import com.novaplay.module.payment.domain.enums.PaymentErrorCode;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class PaymentChannelFactory {

    private final Map<PayChannel, PaymentChannelProvider> providers;

    public PaymentChannelFactory(List<PaymentChannelProvider> providerList) {
        Map<PayChannel, PaymentChannelProvider> map = new EnumMap<>(PayChannel.class);
        for (PaymentChannelProvider provider : providerList) {
            if (provider.channel() != null) {
                map.putIfAbsent(provider.channel(), provider);
            }
        }
        this.providers = Map.copyOf(map);
    }

    public PaymentChannelProvider getProvider(PayChannel channel) {
        PaymentChannelProvider provider = providers.get(channel);
        if (provider == null) {
            throw new BusinessException(PaymentErrorCode.CHANNEL_NOT_FOUND);
        }
        return provider;
    }
}
