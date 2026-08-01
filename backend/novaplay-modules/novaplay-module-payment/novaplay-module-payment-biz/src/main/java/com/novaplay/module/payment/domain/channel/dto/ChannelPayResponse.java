package com.novaplay.module.payment.domain.channel.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ChannelPayResponse {

    private boolean success;
    private String channelTradeNo;
    private String channelRefundNo;
    private String payInfo;
    private String errorMessage;
}
