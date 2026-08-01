package com.novaplay.module.payment.domain.repository;

import com.novaplay.module.payment.domain.enums.PayChannel;
import com.novaplay.module.payment.domain.model.PaymentChannelConfig;

import java.util.List;
import java.util.Optional;

public interface PaymentChannelRepository {

    Optional<PaymentChannelConfig> findByChannel(PayChannel channel);

    List<PaymentChannelConfig> findAll();

    PaymentChannelConfig save(PaymentChannelConfig config);

    void update(PaymentChannelConfig config);
}
