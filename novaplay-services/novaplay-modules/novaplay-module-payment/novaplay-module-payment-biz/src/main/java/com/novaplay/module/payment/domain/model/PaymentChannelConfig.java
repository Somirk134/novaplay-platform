package com.novaplay.module.payment.domain.model;

import com.novaplay.module.payment.domain.enums.ChannelStatus;
import com.novaplay.module.payment.domain.enums.PayChannel;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Payment channel configuration aggregate.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PaymentChannelConfig {

    private Long id;
    private PayChannel channel;
    private String appId;
    private String configJson;
    private ChannelStatus status;

    public boolean isEnabled() {
        return status == ChannelStatus.ENABLED;
    }

    public void disable() {
        this.status = ChannelStatus.DISABLED;
    }

    public void enable() {
        this.status = ChannelStatus.ENABLED;
    }
}
