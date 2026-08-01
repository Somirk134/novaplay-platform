package com.novaplay.module.payment.domain.channel.dto;

import com.novaplay.module.payment.domain.enums.PayChannel;
import com.novaplay.module.payment.domain.enums.PayScene;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ChannelPayRequest {

    private String paymentNo;
    private String refundNo;
    private Long orderId;
    private Long userId;
    private Long amount;
    private PayChannel channel;
    private PayScene scene;
    private String appId;
    private String configJson;
    private String notifyBody;
    private String signature;
}
